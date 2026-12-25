package com.typecoh.user.infrastructure.persistence.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.typecoh.model.exception.TypecohException;
import com.typecoh.user.errorcode.UserErrorCode;
import com.typecoh.user.infrastructure.persistence.dao.UserDao;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import com.typecoh.user.infrastructure.persistence.service.UserPoService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 用户表持久化服务实现：Wrapper 查询只允许出现在 infrastructure 层
 *
 * @author Typecoh
 */
@Service
@RequiredArgsConstructor
public class UserPoServiceImpl implements UserPoService {

    private final UserDao userDao;

    @Override
    public UserPo getByPhone(String phone) {
        LambdaQueryWrapper<UserPo> wrapper = new LambdaQueryWrapper<UserPo>()
                .eq(UserPo::getPhone, phone)
                .last("limit 1");
        return userDao.getBaseMapper().selectOne(wrapper);
    }

    @Override
    public UserPo getByUserNo(String userNo) {
        LambdaQueryWrapper<UserPo> wrapper = new LambdaQueryWrapper<UserPo>()
                .eq(UserPo::getUserNo, userNo)
                .last("limit 1");
        return userDao.getBaseMapper().selectOne(wrapper);
    }

    @Override
    public int countByPhone(String phone) {
        LambdaQueryWrapper<UserPo> wrapper = new LambdaQueryWrapper<UserPo>()
                .eq(UserPo::getPhone, phone);
        Long count = userDao.getBaseMapper().selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }

    @Override
    public boolean save(UserPo po) {
        try {
            return userDao.getBaseMapper().insert(po) == 1;
        } catch (DuplicateKeyException e) {
            throw new TypecohException(UserErrorCode.USER_EXIST);
        }
    }

    @Override
    public boolean updateById(UserPo po) {
        return userDao.getBaseMapper().updateById(po) == 1;
    }
}
