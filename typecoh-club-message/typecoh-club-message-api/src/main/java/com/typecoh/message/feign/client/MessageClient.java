package com.typecoh.message.feign.client;

import com.typecoh.message.api.MessageApi;
import com.typecoh.message.dto.req.feishu.FeishuMessageSendReqDTO;
import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.message.dto.req.sms.VerifyCodeSendReqDTO;
import com.typecoh.message.feign.fallback.MessageClientFallbackFactory;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 调用 message 服务的 Feign 客户端（随 message-api 发布，供其他服务依赖后直接使用）。
 * <p>
 * 继承本服务对外契约 {@link MessageApi}，补齐 HTTP 方法映射；
 * contextId 与 Nacos spring.cloud.openfeign.client.config 下的超时配置 key 保持一致。
 *
 * @author Typecoh
 */
@FeignClient(name = "typecoh-club-message",
        contextId = "messageFeignClient",
        path = "/api/message",
        fallbackFactory = MessageClientFallbackFactory.class)
public interface MessageClient{

    @PostMapping("/sms/send")
    ApiResult<VoidResDto> sendSms(@RequestBody SmsSendReqDTO req);

    @PostMapping("/sms/verify-code")
    ApiResult<VoidResDto> sendVerifyCode(@RequestBody VerifyCodeSendReqDTO req);

    @PostMapping("/feishu/send")
    ApiResult<VoidResDto> sendFeishuMessage(@RequestBody FeishuMessageSendReqDTO req);
}
