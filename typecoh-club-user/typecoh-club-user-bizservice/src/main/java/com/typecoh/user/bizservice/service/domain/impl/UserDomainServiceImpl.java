package com.typecoh.user.bizservice.service.domain.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.typecoh.common.utils.AssertUtil;
import com.typecoh.model.errorcode.BaseErrorCode;
import com.typecoh.user.bizservice.service.domain.UserDomainService;
import com.typecoh.user.enums.UserStatusEnum;
import com.typecoh.user.errorcode.UserErrorCode;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import com.typecoh.user.infrastructure.persistence.service.UserPoService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * 用户领域服务实现：事务只包裹写数据，校验等非 DB 操作在事务外
 *
 * @author Typecoh
 */
@Service
@RequiredArgsConstructor
public class UserDomainServiceImpl implements UserDomainService {

    private final UserPoService userPoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserPo register(String phone, String rawPassword, String nickname, String email) {
        AssertUtil.notBlank(phone, BaseErrorCode.INVALID_PARAMETER, "手机号不能为空");
        AssertUtil.notBlank(rawPassword, BaseErrorCode.INVALID_PARAMETER, "密码不能为空");
        boolean phoneExists = userPoService.countByPhone(phone) > 0;
        AssertUtil.isFalse(phoneExists, UserErrorCode.PHONE_ALREADY_REGISTERED, "手机号已注册");

        String finalNickname = StringUtils.isNotBlank(nickname) ? nickname : "用户" + phone.substring(Math.max(0, phone.length() - 4));
        UserPo po = UserPo.builder()
                .userNo(UUID.randomUUID().toString().replace("-", ""))
                .phone(phone)
                .email(email)
                .password(BCrypt.hashpw(rawPassword, BCrypt.gensalt()))
                .nickname(finalNickname)
                .status(UserStatusEnum.NORMAL)
                .build();
        boolean saved = userPoService.save(po);
        AssertUtil.isTrue(saved, BaseErrorCode.SERVICE_ERROR, "注册失败");
        return po;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserPo login(String phone, String rawPassword) {
        AssertUtil.notBlank(phone, BaseErrorCode.INVALID_PARAMETER, "手机号不能为空");
        AssertUtil.notBlank(rawPassword, BaseErrorCode.INVALID_PARAMETER, "密码不能为空");
        UserPo po = userPoService.getByPhone(phone);
        AssertUtil.notNull(po, UserErrorCode.USER_NOT_EXIST);
        boolean passwordMatch = BCrypt.checkpw(rawPassword, po.getPassword());
        AssertUtil.isTrue(passwordMatch, UserErrorCode.PASSWORD_ERROR, UserErrorCode.PASSWORD_ERROR.getErrorMsg());
        boolean normal = po.getStatus() == UserStatusEnum.NORMAL;
        AssertUtil.isTrue(normal, UserErrorCode.USER_FROZEN, UserErrorCode.USER_FROZEN.getErrorMsg());

        po.setLastLoginTime(OffsetDateTime.now());
        userPoService.updateById(po);
        return po;
    }

    @Override
    public UserPo forceGetByUserNo(String userNo) {
        AssertUtil.notBlank(userNo, BaseErrorCode.INVALID_PARAMETER, "用户编号不能为空");
        UserPo po = userPoService.getByUserNo(userNo);
        AssertUtil.notNull(po, UserErrorCode.USER_NOT_EXIST);
        return po;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UserPo po) {
        AssertUtil.notNull(po, BaseErrorCode.INVALID_PARAMETER, "用户信息不能为空");
        boolean updated = userPoService.updateById(po);
        AssertUtil.isTrue(updated, BaseErrorCode.SERVICE_ERROR, "修改个人信息失败");
    }
}
