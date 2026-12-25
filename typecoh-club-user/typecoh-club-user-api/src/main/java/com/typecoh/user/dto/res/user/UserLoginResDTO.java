package com.typecoh.user.dto.res.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 登录出参：AccessToken + 用户信息
 *
 * @author Typecoh
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录结果")
public class UserLoginResDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "AccessToken（RS256 JWT，放入 Authorization: Bearer xxx）")
    private String token;

    @Schema(description = "用户信息")
    private UserInfoResDTO user;
}
