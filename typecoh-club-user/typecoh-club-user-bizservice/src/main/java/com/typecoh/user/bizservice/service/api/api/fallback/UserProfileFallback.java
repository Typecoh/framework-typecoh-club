package com.typecoh.user.bizservice.service.api.api.fallback;

import com.typecoh.user.dto.res.user.UserInfoResDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 用户内部业务降级处理：profile 等用例方法触发熔断时的兜底实现。
 * <p>
 * 由 {@code UserApiServiceImpl#profileFallback} 委托调用，便于后续扩展补偿表 / MQ / 缓存快照。
 *
 * @author Typecoh
 */
@Component
@Slf4j
public class UserProfileFallback {

    /**
     * profile 降级兜底：返回脱敏兜底 DTO，不返回敏感字段。
     */
    public UserInfoResDTO fallbackProfile(String userNo, Throwable t) {
        log.warn("[resilience4j] profile 降级, userNo={}, reason={}", userNo, t.getMessage());
        return UserInfoResDTO.builder()
                .userNo(userNo)
                .nickname("用户服务暂不可用")
                .build();
        // 后续扩展：写本地补偿表 / 发 MQ 稍后重试 / 返回缓存快照
    }
}
