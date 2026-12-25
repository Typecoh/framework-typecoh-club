package com.typecoh.gateway.fallback;

import com.typecoh.model.api.response.ApiResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user")
    public ApiResult<Void> userFallback() {
        return ApiResult.error("SERVICE_DEGRADED", "网关服务-用户服务暂时不可用，请稍后重试");
    }
}