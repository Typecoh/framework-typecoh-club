package com.typecoh.message.feign.fallback;

import com.typecoh.circuitbreaker.fallback.AbstractFallbackFactory;
import com.typecoh.message.dto.req.feishu.FeishuMessageSendReqDTO;
import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.message.dto.req.sms.VerifyCodeSendReqDTO;
import com.typecoh.message.feign.client.MessageClient;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 调用 message 服务熔断降级处理
 *
 * @author Typecoh
 */
@Slf4j
public class MessageClientFallbackFactory extends AbstractFallbackFactory<MessageClient> {

    private static final String SERVICE_NAME = "typecoh-club-message";
    private static final String DEGRADE_MESSAGE = "message-熔断降级处理中！请稍后重试";

    @Override
    protected String getServiceName() {
        return SERVICE_NAME;
    }

    @Override
    protected MessageClient createFallbackInstance(Throwable cause) {

        return new MessageClient() {
            @Override
            public ApiResult<VoidResDto> sendSms(SmsSendReqDTO req) {
                logFallbackMethod("sendSms", req);
                return ApiResult.error(DEGRADE_MESSAGE);
            }

            @Override
            public ApiResult<VoidResDto> sendVerifyCode(VerifyCodeSendReqDTO req) {
                logFallbackMethod("sendVerifyCode", req);
                return ApiResult.error(DEGRADE_MESSAGE);
            }

            @Override
            public ApiResult<VoidResDto> sendFeishuMessage(FeishuMessageSendReqDTO req) {
                logFallbackMethod("sendFeishuMessage", req);
                return ApiResult.error(DEGRADE_MESSAGE);
            }
        };
    }
}
