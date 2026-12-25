package com.typecoh.user.handler;

import com.typecoh.model.handler.AbstractByteEnumTypeHandler;
import com.typecoh.user.enums.UserStatusEnum;

/**
 * 用户状态枚举 TypeHandler：入库存 byte，出库还原枚举
 *
 * @author Typecoh
 */
public class UserStatusEnumTypeHandler extends AbstractByteEnumTypeHandler<UserStatusEnum> {
    public UserStatusEnumTypeHandler() {
        super(UserStatusEnum.class);
    }
}
