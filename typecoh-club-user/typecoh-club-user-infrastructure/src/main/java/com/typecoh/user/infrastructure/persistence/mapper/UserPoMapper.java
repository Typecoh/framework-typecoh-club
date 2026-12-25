package com.typecoh.user.infrastructure.persistence.mapper;

import com.typecoh.model.mybatis.mapper.TypecohBaseMapper;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper
 *
 * @author Typecoh
 */
@Mapper
public interface UserPoMapper extends TypecohBaseMapper<UserPo> {
}
