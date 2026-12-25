package com.typecoh.user.infrastructure.persistence.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typecoh.user.infrastructure.persistence.mapper.UserPoMapper;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import org.springframework.stereotype.Repository;

/**
 * 用户表 Dao
 *
 * @author Typecoh
 */
@Repository
public class UserDao extends ServiceImpl<UserPoMapper, UserPo> {
}
