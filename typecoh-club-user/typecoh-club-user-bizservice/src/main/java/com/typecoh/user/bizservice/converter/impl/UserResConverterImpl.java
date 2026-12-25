package com.typecoh.user.bizservice.converter.impl;

import com.typecoh.user.bizservice.converter.UserResConverter;
import com.typecoh.user.dto.res.user.UserInfoResDTO;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户出参转换器实现：PO -> DTO，绝不透出 password
 *
 * @author Typecoh
 */
@Component
public class UserResConverterImpl implements UserResConverter {

    @Override
    public UserInfoResDTO po2ApiDto(UserPo po) {
        if (po == null) {
            return null;
        }
        return UserInfoResDTO.builder()
                .id(po.getId())
                .userNo(po.getUserNo())
                .phone(po.getPhone())
                .email(po.getEmail())
                .nickname(po.getNickname())
                .avatarFid(po.getAvatarFid())
                .bio(po.getBio())
                .status(po.getStatus())
                .lastLoginTime(po.getLastLoginTime())
                .createTime(po.getCreateTime())
                .modifyTime(po.getModifyTime())
                .build();
    }

    @Override
    public List<UserInfoResDTO> poList2ApiDtoList(List<UserPo> poList) {
        if (poList == null) {
            return null;
        }
        List<UserInfoResDTO> list = new ArrayList<>(poList.size());
        for (UserPo po : poList) {
            list.add(po2ApiDto(po));
        }
        return list;
    }
}
