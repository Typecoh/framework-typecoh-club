package com.typecoh.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.typecoh.common.context.UserContext;
import com.typecoh.gateway.auth.JwtTokenParser;
import com.typecoh.gateway.blacklist.TokenBlackLIstProvider;
import com.typecoh.gateway.properties.GatewayAuthProperties;
import com.typecoh.gateway.constant.GatewayConstants;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.constants.HeadConstants;
import com.typecoh.model.enums.BaseStatusEnum;
import com.typecoh.model.errorcode.BaseErrorCode;
import com.typecoh.model.errorcode.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Token 校验过滤器：解析 Token、查黑名单、验签，用户信息透传下游。
 *
 * @author Typecoh
 */
@Slf4j
public class AuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private final GatewayAuthProperties authProperties;
    private final JwtTokenParser jwtTokenParser;
    private final TokenBlackLIstProvider tokenBlackLIstProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthenticationGlobalFilter(GatewayAuthProperties authProperties,
                                      JwtTokenParser jwtTokenParser,
                                      TokenBlackLIstProvider tokenBlackLIstProvider) {
        this.authProperties = authProperties;
        this.jwtTokenParser = jwtTokenParser;
        this.tokenBlackLIstProvider = tokenBlackLIstProvider;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        boolean isWhiteList = Boolean.TRUE.equals(exchange.getAttribute(GatewayConstants.ATTR_WHITE_LIST));

        if (isWhiteList) {
            log.debug("[gateway][auth] 白名单路径, 直接放行");
            return chain.filter(exchange);
        }

        String token = resolveToken(exchange.getRequest());
        if (!StringUtils.hasText(token)) {
            return writeError(exchange, BaseErrorCode.ACCESS_TOKEN_IS_EMPTY);
        }

        UserContext userContext = jwtTokenParser.parse(token);
        if (userContext == null) {
            return writeError(exchange, BaseErrorCode.ACCESS_TOKEN_EXPIRED);
        }

        return tokenBlackLIstProvider.getBlacklistReason(userContext.getTokenId())
                .flatMap(reason -> {
                    BaseStatusEnum baseStatusEnum = BaseStatusEnum.fromValue(reason);
                    log.warn("[gateway][auth] token 命中黑名单, userNo={}, tokenId={}, reason={}",
                            userContext.getUserNo(), userContext.getTokenId(), reason);
                    return writeError(exchange, baseStatusEnum);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    ServerHttpRequest mutated = mutateRequest(exchange.getRequest(), userContext);
                    return chain.filter(exchange.mutate().request(mutated).build());
                }));
    }

    private String resolveToken(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(authProperties.getTokenHeader());
        if (!StringUtils.hasText(header)) {
            return null;
        }
        String prefix = authProperties.getTokenPrefix();
        if (StringUtils.hasText(prefix)) {
            if (header.startsWith(prefix)) {
                return header.substring(prefix.length()).trim();
            }
            return header.trim();
        }
        return header.trim();
    }

    private ServerHttpRequest mutateRequest(ServerHttpRequest request, UserContext userContext) {
        return request.mutate()
                .headers(headers -> {
                    // userNo 下游不 decode，保持原样
                    headers.set(HeadConstants.USER_NO, userContext.getUserNo());

                    // 以下 4 个字段下游 UserContextInterceptor/AdminContextInterceptor 会做 URLDecoder.decode，
                    if (StringUtils.hasText(userContext.getNickname())) {
                        headers.set(HeadConstants.USER_NICKNAME, encodeHeader(userContext.getNickname()));
                    }
                    if (StringUtils.hasText(userContext.getPhone())) {
                        headers.set(HeadConstants.USER_PHONE, encodeHeader(userContext.getPhone()));
                    }
                    if (StringUtils.hasText(userContext.getEmail())) {
                        headers.set(HeadConstants.USER_EMAIL, encodeHeader(userContext.getEmail()));
                    }
                    if (StringUtils.hasText(userContext.getTokenId())) {
                        headers.set(HeadConstants.TOKEN_ID, encodeHeader(userContext.getTokenId()));
                    }

                    // permissions 是逗号分隔串，下游按逗号 split 且不 decode，不能整体 encode
                    if (userContext.getPermissions() != null && !userContext.getPermissions().isEmpty()) {
                        headers.set(HeadConstants.USER_PERMISSIONS, String.join(",", userContext.getPermissions()));
                    }
                })
                .build();
    }

    /**
     * 与下游 {@code UserContextInterceptor.decodeHeader} 成对：写入 header 前 URL 编码。
     */
    private String encodeHeader(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }


    private Mono<Void> writeError(ServerWebExchange exchange, ErrorCode errorCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // 与业务服务统一使用 ApiResult 契约：code / message / data
        ApiResult<Void> body = ApiResult.error(errorCode, errorCode.getErrorMsg());

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (Exception e) {
            bytes = ("{\"code\":\"" + errorCode.getErrorCode() + "\",\"message\":\""
                    + errorCode.getErrorMsg() + "\",\"data\":null}")
                    .getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return GatewayConstants.AUTHENTICATION_GLOBAL_FILTER_ORDER;
    }
}
