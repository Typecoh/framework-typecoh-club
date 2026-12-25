package com.typecoh.gateway.constant;

/**
 * 网关通用常量。
 *
 * @author Typecoh
 */
public final class GatewayConstants {

    private GatewayConstants() {
    }

    public static final String ATTR_WHITE_LIST = "NO_AUTHORIZATION_WHITE_LIST_URL";

    public static final int URL_WHITE_LIST_GLOBAL_FILTER_ORDER = -100;

    public static final int AUTHENTICATION_GLOBAL_FILTER_ORDER = -90;

    public static final int RATE_LIMIT_GLOBAL_FILTER_ORDER = -85;
}
