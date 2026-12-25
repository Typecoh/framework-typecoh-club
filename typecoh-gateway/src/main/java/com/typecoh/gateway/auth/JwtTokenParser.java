package com.typecoh.gateway.auth;

import com.typecoh.common.context.UserContext;
import com.typecoh.gateway.properties.GatewayAuthProperties;
import com.typecoh.model.constants.HeadConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;

import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JWT 解析器：RSA 公钥验签并解析 Token。
 *
 * @author Typecoh
 */
@Slf4j
public class JwtTokenParser {

    private final Key verifyKey;

    public JwtTokenParser(GatewayAuthProperties gatewayAuthProperties) {
        this.verifyKey = buildVerifyKey(gatewayAuthProperties.getPublicKey());
    }

    /**
     * 解析并验签 Token。签名无效 / 已过期 / 无法解析返回 null。
     */
    public UserContext parse(String token) {
        try {
            Jws<Claims> jws = Jwts.parserBuilder()
                    .setSigningKey(verifyKey)
                    .build()
                    .parseClaimsJws(token);

            Claims claims = jws.getBody();
            if (claims.getExpiration() != null && claims.getExpiration().before(new Date())) {
                log.warn("[gateway][auth] token 已过期, exp={}", claims.getExpiration());
                return null;
            }

            UserContext userContext = new UserContext();
            userContext.setUserNo(claimString(claims, HeadConstants.CLAIM_USER_NO));
            userContext.setTokenId(claimString(claims, HeadConstants.CLAIM_TOKEN_ID));
            userContext.setNickname(claimString(claims, HeadConstants.CLAIM_NICKNAME));
            userContext.setPhone(claimString(claims, HeadConstants.CLAIM_PHONE));
            userContext.setEmail(claimString(claims, HeadConstants.CLAIM_EMAIL));
            // UserContext 的 permissions 无默认值，必须显式设为非 null，避免 NPE
            userContext.setPermissions(claimSet(claims, HeadConstants.CLAIM_PERMISSIONS));
            return userContext;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("[gateway][auth] token 解析失败: {}", e.getMessage());
            return null;
        }
    }

    private String claimString(Claims claims, String name) {
        Object v = claims.get(name);
        return v == null ? null : String.valueOf(v);
    }

    private Set<String> claimSet(Claims claims, String name) {
        Object v = claims.get(name);
        if (v instanceof Collection<?> coll) {
            Set<String> result = new LinkedHashSet<>();
            for (Object item : coll) {
                if (item != null) {
                    result.add(String.valueOf(item));
                }
            }
            return result;
        }
        return Set.of();
    }

    /**
     * 支持 PKCS#8 base64 编码的 RSA 公钥；也支持裸 base64。
     */
    private Key buildVerifyKey(String publicKeyPem) {
        if (publicKeyPem == null || publicKeyPem.isBlank()) {
            throw new IllegalStateException("typecoh.gateway.auth.public-key 未配置，无法验签 JWT");
        }
        String base64 = publicKeyPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);
            return publicKey;
        } catch (Exception e) {
            throw new IllegalStateException("typecoh.gateway.auth.public-key 不是合法的 RSA 公钥(X.509/SPKI base64)，无法验签 JWT", e);
        }
    }
}
