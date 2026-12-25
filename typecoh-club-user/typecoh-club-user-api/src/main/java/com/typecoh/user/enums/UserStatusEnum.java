package com.typecoh.user.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.ser.Serializers;
import com.typecoh.model.enums.BaseStatusEnum;
import com.typecoh.model.exception.TypecohException;
import com.typecoh.model.inter.BaseByteEnum;
import com.typecoh.user.errorcode.UserErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 用户状态：1-正常 2-冻结 3-注销
 *
 * @author Typecoh
 */
@Getter
@AllArgsConstructor
public enum UserStatusEnum implements BaseByteEnum {

    NORMAL((byte) 1, "正常"),
    LOGOUT((byte) 2, "退出"),
    CANCELLED((byte) 3, "注销"),
    KICKED((byte) 4, "被踢");

    private static final Map<Byte, UserStatusEnum> MAP = new HashMap<>(3);

    static {
        for (UserStatusEnum e : UserStatusEnum.values()) {
            MAP.put(e.getValue(), e);
        }
    }

    private final Byte value;
    private final String desc;

    @JsonCreator
    public static UserStatusEnum fromValue(Byte value) {
        UserStatusEnum result = getByValue(value);
        if (result == null) {
            throw new TypecohException(UserErrorCode.INVALID_PARAMETER, "不支持的用户状态值: " + value);
        }
        return result;
    }

    public static UserStatusEnum getByValue(Byte value) {
        return MAP.get(value);
    }

    @JsonValue
    @Override
    public Byte getValue() {
        return value;
    }

    public boolean checkByValue(Byte value) {
        return Objects.equals(this.getValue(), value);
    }
}
