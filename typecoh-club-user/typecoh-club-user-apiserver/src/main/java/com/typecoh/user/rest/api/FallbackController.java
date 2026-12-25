package com.typecoh.user.rest.api;

import com.typecoh.common.annotation.PublicApi;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import com.typecoh.user.bizservice.service.api.api.UserApiService;
import com.typecoh.user.bizservice.service.external.SmsClientService;
import com.typecoh.user.dto.res.user.UserInfoResDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 降级/超时测试接口：分别验证网关超时、Feign 调用降级、服务内部 @CircuitBreaker 降级。
 *
 * @author Typecoh
 */
@RestController
@RequestMapping(value = "/api/user", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
@AllArgsConstructor
public class FallbackController {

    private final SmsClientService smsClientService;

    private final UserApiService userApiService;

    @PublicApi
    @GetMapping("/timeout")
    public ApiResult<String> timeout() throws InterruptedException {
        Thread.sleep(5000L);
        return ApiResult.success("延迟 5 秒完成");
    }

    // 网关 - 下游服务
    @GetMapping("/fallback")
    public ApiResult<String> fallback() throws InterruptedException {
        Thread.sleep(5000L);
        return ApiResult.success("延迟 5 秒完成");
    }

    // 外部调用：验证 Feign 熔断降级
    @GetMapping("/external/fallback")
    public ApiResult<VoidResDto> sendSms(@RequestParam String phone, @RequestParam String content) {
        return smsClientService.sendSms(phone, content);
    }

    /**
     * 服务内部降级：走被 @CircuitBreaker 注解的 userApiService.profile（必须走代理，不能直接调 fallback）。
     * 传一个不存在的 userNo 即可让 profile 内部查询抛 USER_NOT_EXIST，从而触发降级；
     * 连续失败达到基数后熔断 OPEN，后续请求不再进 profile 直接返回兜底。
     */
    @GetMapping("/internal/fallback")
    public ApiResult<UserInfoResDTO> internal(@RequestParam String userNo) {
        return ApiResult.success(userApiService.profile(userNo));
    }
}
