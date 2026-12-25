package com.typecoh.message.service.api.message;

import com.typecoh.message.dto.req.feishu.FeishuMessageSendReqDTO;
import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.message.dto.req.sms.VerifyCodeSendReqDTO;

/**
 * 消息发送应用服务接口：短信、验证码、飞书消息。
 *
 * @author Typecoh
 */
public interface MessageSendService {

    void sendSms(SmsSendReqDTO req);

    void sendVerifyCode(VerifyCodeSendReqDTO req);

    void sendFeishuMessage(FeishuMessageSendReqDTO req);
}
