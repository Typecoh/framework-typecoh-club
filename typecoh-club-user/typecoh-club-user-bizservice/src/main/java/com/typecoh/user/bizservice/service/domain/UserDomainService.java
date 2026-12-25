package com.typecoh.user.bizservice.service.domain;

import com.typecoh.user.infrastructure.persistence.po.UserPo;

/**
 * 用户领域服务：承载业务规则与事务边界
 *
 * @author Typecoh
 */
public interface UserDomainService {

    UserPo register(String phone, String rawPassword, String nickname, String email);

    UserPo login(String phone, String rawPassword);

    UserPo forceGetByUserNo(String userNo);

    void updateProfile(UserPo po);
}
