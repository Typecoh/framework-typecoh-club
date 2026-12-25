package com.typecoh.user.bizservice.service.external;

import com.typecoh.message.dto.req.sms.SmsSendReqDTO;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import com.typecoh.message.feign.client.MessageClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 短信发送外部调用：通过 Feign 调用 typecoh-club-message，
 * 超时 / 熔断 / 降级由 OpenFeign CircuitBreaker + {@code MessageFeignClientFallbackFactory} 统一处理。
 *
 * @author Typecoh
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsClientService {

    private final MessageClient messageFeignClient;

    /**
     * 发送短信：组装请求并委托 Feign 客户端，降级响应直接透传。
     */
    public ApiResult<VoidResDto> sendSms(String phone, String content) {
        SmsSendReqDTO req = SmsSendReqDTO.builder()
                .phone(phone)
                .content(content)
                .build();
        ApiResult<VoidResDto> result = messageFeignClient.sendSms(req);
        log.info("[sms] 短信发送调用完成, phone={}, code={}", phone, result == null ? "null" : result.getCode());
        return result;
    }
}
