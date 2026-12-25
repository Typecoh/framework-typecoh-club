package com.typecoh.user.dto.res.user;

import com.typecoh.user.enums.UserStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 用户信息出参（不含密码）
 *
 * @author Typecoh
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户信息")
public class UserInfoResDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;
    @Schema(description = "用户编号")
    private String userNo;
    @Schema(description = "手机号")
    private String phone;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "头像文件ID")
    private String avatarFid;
    @Schema(description = "简介")
    private String bio;
    @Schema(description = "状态: 1-正常 2-冻结 3-注销 4-被踢")
    private UserStatusEnum status;
    @Schema(description = "上次登录时间")
    private OffsetDateTime lastLoginTime;
    @Schema(description = "创建时间")
    private OffsetDateTime createTime;
    @Schema(description = "修改时间")
    private OffsetDateTime modifyTime;
}
