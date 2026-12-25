package com.typecoh.user.bizservice.service.external;

import com.typecoh.common.utils.AssertUtil;
import com.typecoh.model.constants.HeadConstants;
import com.typecoh.user.errorcode.UserErrorCode;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import com.typecoh.user.infrastructure.properties.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * JWT 签发器：从 JKS 密钥库加载 RSA 私钥，按网关共享契约 {@link HeadConstants} 写 claim。
 * <p>
 * 不设置 exp（按约定签永久 token），如需吊销由网关 token 黑名单按 jti 控制。
 *
 * @author Typecoh
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;

    private PrivateKey privateKey;

    @PostConstruct
    public void init() {
        AssertUtil.notBlank(jwtProperties.getKeystorePath(), UserErrorCode.JWT_KEY_ERROR, "JKS 密钥库路径不能为空");
        AssertUtil.notBlank(jwtProperties.getKeystorePassword(), UserErrorCode.JWT_KEY_ERROR, "JKS 密钥库密码不能为空");
        AssertUtil.notBlank(jwtProperties.getKeystoreAlias(), UserErrorCode.JWT_KEY_ERROR, "JKS 私钥别名不能为空");
        try {
            KeyStore keyStore = KeyStore.getInstance("JKS");
            try (InputStream in = Files.newInputStream(Path.of(jwtProperties.getKeystorePath()))) {
                keyStore.load(in, jwtProperties.getKeystorePassword().toCharArray());
            }
            this.privateKey = (PrivateKey) keyStore.getKey(
                    jwtProperties.getKeystoreAlias(), jwtProperties.getKeystorePassword().toCharArray());
            AssertUtil.notNull(this.privateKey, UserErrorCode.JWT_KEY_ERROR, "JKS 中未找到对应别名的私钥");
            log.info("[user][jwt] JKS 私钥加载成功, alias={}", jwtProperties.getKeystoreAlias());
        } catch (Exception e) {
            throw new IllegalStateException("JWT 私钥加载失败: " + e.getMessage(), e);
        }
    }

    /**
     * 为用户签发 RS256 AccessToken。
     */
    public String createToken(UserPo user) {
        String tokenId = UUID.randomUUID().toString().replace("-", "");
        var builder = Jwts.builder()
                .setSubject(user.getUserNo())
                .setId(tokenId)
                .setIssuer(jwtProperties.getIssuer())
                .setIssuedAt(new Date())
                .claim(HeadConstants.CLAIM_TOKEN_ID, tokenId)
                .claim(HeadConstants.CLAIM_PERMISSIONS, List.of("USER"));
        if (StringUtils.hasText(user.getNickname())) {
            builder.claim(HeadConstants.CLAIM_NICKNAME, user.getNickname());
        }
        if (StringUtils.hasText(user.getPhone())) {
            builder.claim(HeadConstants.CLAIM_PHONE, user.getPhone());
        }
        if (StringUtils.hasText(user.getEmail())) {
            builder.claim(HeadConstants.CLAIM_EMAIL, user.getEmail());
        }
        return builder.signWith(privateKey, SignatureAlgorithm.RS256).compact();
    }
}
