package com.typecoh.message.api;

import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import com.typecoh.message.dto.req.feishu.FeishuMessageSendReqDTO;
import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.message.dto.req.sms.VerifyCodeSendReqDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 消息发送 Feign 契约：本服务对外提供短信、验证码、飞书消息等发送能力。
 *
 * @author Typecoh
 */
@Tag(name = "消息发送")
public interface MessageApi {

    @Operation(summary = "发送短信", description = "Feign调用-发送短信")
    ApiResult<VoidResDto> sendSms(@Parameter(description = "短信发送请求") @RequestBody SmsSendReqDTO req);

    @Operation(summary = "发送验证码", description = "Feign调用-发送短信验证码")
    ApiResult<VoidResDto> sendVerifyCode(@Parameter(description = "验证码发送请求") @RequestBody VerifyCodeSendReqDTO req);

    @Operation(summary = "发送飞书消息", description = "Feign调用-发送飞书消息")
    ApiResult<VoidResDto> sendFeishuMessage(@Parameter(description = "飞书消息发送请求") @RequestBody FeishuMessageSendReqDTO req);
}
