package com.typecoh.message.service.api.message.impl;

import com.typecoh.message.dto.req.feishu.FeishuMessageSendReqDTO;
import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.message.dto.req.sms.VerifyCodeSendReqDTO;
import com.typecoh.message.properties.MessageMockProperties;
import com.typecoh.message.service.api.message.MessageSendService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 消息发送应用服务实现：当前仅打印日志占位，真实短信/飞书通道待接入。
 *
 * @author Typecoh
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageSendServiceImpl implements MessageSendService {

    private final MessageMockProperties mockProperties;

    @Override
    @SneakyThrows
    public void sendSms(SmsSendReqDTO req) {
//        applyMock("sendSms");
        Thread.sleep(5000);
        log.info("[message] 发送短信, phone={}, content={}", req.getPhone(), req.getContent());
    }

    @Override
    public void sendVerifyCode(VerifyCodeSendReqDTO req) {
        applyMock("sendVerifyCode");
        log.info("[message] 发送验证码, phone={}, scene={}", req.getPhone(), req.getScene());
    }

    @Override
    public void sendFeishuMessage(FeishuMessageSendReqDTO req) {
        applyMock("sendFeishuMessage");
        log.info("[message] 发送飞书消息, chatId={}, msgType={}, content={}",
                req.getChatId(), req.getMsgType(), req.getContent());
    }

    /** 模拟外部通道延迟/故障，供调用方验证超时、重试与熔断 */
    private void applyMock(String channel) {
        if (!mockProperties.isEnabled()) {
            return;
        }
        if (mockProperties.getDelayMs() > 0L) {
            try {
                Thread.sleep(mockProperties.getDelayMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("消息通道模拟延迟被中断", e);
            }
        }
        if (mockProperties.isFail()) {
            log.warn("[message] 模拟消息通道故障, channel={}", channel);
            throw new MessageChannelMockException("消息通道模拟故障, channel=" + channel);
        }
    }

    /** 模拟通道异常（调用方 Resilience4j 可按异常类型决定重试/降级） */
    public static class MessageChannelMockException extends RuntimeException {
        public MessageChannelMockException(String message) {
            super(message);
        }
    }
}
