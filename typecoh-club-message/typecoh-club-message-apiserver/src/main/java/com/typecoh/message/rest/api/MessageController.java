package com.typecoh.message.rest.api;

import com.typecoh.message.api.MessageApi;
import com.typecoh.message.dto.req.feishu.FeishuMessageSendReqDTO;
import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.message.dto.req.sms.VerifyCodeSendReqDTO;
import com.typecoh.message.service.api.message.MessageSendService;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息发送 Controller：实现 api/feign 契约，供其他服务通过 Feign 或 HTTP 调用。
 *
 * @author Typecoh
 */
@RestController
@RequestMapping(value = "/api/message", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MessageController implements MessageApi {

    private final MessageSendService messageSendService;

    /** 对应 6.4 例子 B 中 WebClient 调用的 /sms/send */
    @Override
    @PostMapping("/sms/send")
    public ApiResult<VoidResDto> sendSms(@Valid @RequestBody SmsSendReqDTO req) {
        messageSendService.sendSms(req);
        return ApiResult.success();
    }

    @Override
    @PostMapping("/sms/verify-code")
    public ApiResult<VoidResDto> sendVerifyCode(@Valid @RequestBody VerifyCodeSendReqDTO req) {
        messageSendService.sendVerifyCode(req);
        return ApiResult.success();
    }

    @Override
    @PostMapping("/feishu/send")
    public ApiResult<VoidResDto> sendFeishuMessage(@Valid @RequestBody FeishuMessageSendReqDTO req) {
        messageSendService.sendFeishuMessage(req);
        return ApiResult.success();
    }
}
