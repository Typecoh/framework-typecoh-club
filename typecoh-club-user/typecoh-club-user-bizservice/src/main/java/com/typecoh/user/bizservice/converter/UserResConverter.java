package com.typecoh.user.bizservice.converter;

import com.typecoh.user.dto.res.user.UserInfoResDTO;
import com.typecoh.user.infrastructure.persistence.po.UserPo;

import java.util.List;

/**
 * 用户出参转换器
 *
 * @author Typecoh
 */
public interface UserResConverter {

    UserInfoResDTO po2ApiDto(UserPo po);

    List<UserInfoResDTO> poList2ApiDtoList(List<UserPo> poList);
}
