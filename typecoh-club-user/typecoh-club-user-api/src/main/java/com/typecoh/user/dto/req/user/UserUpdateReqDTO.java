package com.typecoh.user.dto.req.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 修改个人信息入参
 *
 * @author Typecoh
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "修改个人信息入参")
public class UserUpdateReqDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Size(max = 64, message = "昵称长度不能超过64")
    @Schema(description = "昵称")
    private String nickname;

    @Size(max = 128, message = "邮箱长度不能超过128")
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 512, message = "简介长度不能超过512")
    @Schema(description = "简介")
    private String bio;

    @Size(max = 512, message = "头像文件ID长度不能超过512")
    @Schema(description = "头像文件ID")
    private String avatarFid;
}
