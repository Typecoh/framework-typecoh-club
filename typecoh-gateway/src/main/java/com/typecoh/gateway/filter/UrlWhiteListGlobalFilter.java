package com.typecoh.gateway.filter;

import com.typecoh.gateway.constant.GatewayConstants;
import com.typecoh.gateway.whitelist.RedisWhitelistProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * 白名单校验过滤器：路径精确匹配命中后打标记，供 Token 校验层判断放行。
 *
 * @author Typecoh
 */
@Slf4j
public class UrlWhiteListGlobalFilter implements GlobalFilter, Ordered {

    private final RedisWhitelistProvider whitelistProvider;

    public UrlWhiteListGlobalFilter(RedisWhitelistProvider whitelistProvider) {
        this.whitelistProvider = whitelistProvider;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        Set<String> whitelist = whitelistProvider.getWhitelist();
        if (whitelist == null || whitelist.isEmpty()) {
            return chain.filter(exchange);
        }

        boolean matched = whitelist.contains(path);

        if (matched) {
            exchange.getAttributes().put(GatewayConstants.ATTR_WHITE_LIST, Boolean.TRUE);
            log.debug("[gateway][whitelist] 命中白名单, path={}", path);
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return GatewayConstants.URL_WHITE_LIST_GLOBAL_FILTER_ORDER;
    }
}
