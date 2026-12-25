package com.typecoh.user.infrastructure.persistence.service;

import com.typecoh.user.infrastructure.persistence.po.UserPo;

/**
 * 用户表持久化服务
 *
 * @author Typecoh
 */
public interface UserPoService {

    UserPo getByPhone(String phone);

    UserPo getByUserNo(String userNo);

    int countByPhone(String phone);

    boolean save(UserPo po);

    boolean updateById(UserPo po);
}
