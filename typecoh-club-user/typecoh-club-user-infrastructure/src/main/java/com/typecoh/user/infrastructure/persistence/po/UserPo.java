package com.typecoh.user.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.typecoh.model.po.impl.BasePo;
import com.typecoh.user.enums.UserStatusEnum;
import com.typecoh.user.handler.UserStatusEnumTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;

/**
 * 用户表实体
 *
 * @author Typecoh
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "club_user", autoResultMap = true)
public class UserPo extends BasePo {

    /** 用户编号（业务唯一标识） */
    private String userNo;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 密码（BCrypt 密文） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像文件ID */
    private String avatarFid;

    /** 简介 */
    private String bio;

    /** 状态：1-正常 2-冻结 3-注销 */
    @TableField(value = "status", typeHandler = UserStatusEnumTypeHandler.class)
    private UserStatusEnum status;

    /** 上次登录时间 */
    private OffsetDateTime lastLoginTime;
}
