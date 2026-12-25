package com.typecoh.user.bizservice.service.api.api.impl;

import com.typecoh.common.redis.utils.StringRedisUtil;
import com.typecoh.common.utils.AssertUtil;
import com.typecoh.model.enums.BaseStatusEnum;
import com.typecoh.model.errorcode.BaseErrorCode;
import com.typecoh.user.bizservice.converter.UserResConverter;
import com.typecoh.user.bizservice.service.api.api.UserApiService;
import com.typecoh.user.bizservice.service.api.api.fallback.UserProfileFallback;
import com.typecoh.user.bizservice.service.domain.UserDomainService;
import com.typecoh.user.bizservice.service.external.JwtTokenProvider;
import com.typecoh.user.dto.req.user.UserLoginReqDTO;
import com.typecoh.user.dto.req.user.UserRegisterReqDTO;
import com.typecoh.user.dto.req.user.UserUpdateReqDTO;
import com.typecoh.user.dto.res.user.UserInfoResDTO;
import com.typecoh.user.dto.res.user.UserLoginResDTO;
import com.typecoh.user.enums.UserStatusEnum;
import com.typecoh.user.infrastructure.persistence.po.UserPo;
import com.typecoh.user.infrastructure.properties.BlacklistProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户应用服务实现
 *
 * @author Typecoh
 */
@Service
@RequiredArgsConstructor
public class UserApiServiceImpl implements UserApiService {

    private final UserDomainService userDomainService;
    private final UserResConverter userResConverter;
    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisUtil stringRedisUtil;
    private final BlacklistProperties blacklistProperties;
    private final UserProfileFallback userProfileFallback;

    @Override
    public UserInfoResDTO register(UserRegisterReqDTO req) {
        UserPo po = userDomainService.register(
                req.getPhone(), req.getPassword(), req.getNickname(), req.getEmail());
        return userResConverter.po2ApiDto(po);
    }

    @Override
    public UserLoginResDTO login(UserLoginReqDTO req) {
        UserPo po = userDomainService.login(req.getPhone(), req.getPassword());
        String token = jwtTokenProvider.createToken(po);
        return UserLoginResDTO.builder()
                .token(token)
                .user(userResConverter.po2ApiDto(po))
                .build();
    }

    @Override
    @CircuitBreaker(name = "userProfileCB", fallbackMethod = "profileFallback")
    public UserInfoResDTO profile(String userNo) {
        UserPo po = userDomainService.forceGetByUserNo(userNo);
        return userResConverter.po2ApiDto(po);
    }

    /**
     * fallback 签名 = 原方法参数 + 末尾 Throwable，返回类型必须兼容；实现委托给独立降级类。
     * 注意：fallback 方法必须和被熔断的方法在同一个类里，且必须是 public。
     */
    public UserInfoResDTO profileFallback(String userNo, Throwable t) {
        return userProfileFallback.fallbackProfile(userNo, t);
    }

    @Override
    public void updateProfile(String userNo, UserUpdateReqDTO req) {
        UserPo po = userDomainService.forceGetByUserNo(userNo);
        if (req.getNickname() != null) {
            po.setNickname(req.getNickname());
        }
        if (req.getEmail() != null) {
            po.setEmail(req.getEmail());
        }
        if (req.getBio() != null) {
            po.setBio(req.getBio());
        }
        if (req.getAvatarFid() != null) {
            po.setAvatarFid(req.getAvatarFid());
        }
        userDomainService.updateProfile(po);
    }

    @Override
    public void logout(String tokenId) {
        AssertUtil.notBlank(tokenId, BaseErrorCode.ACCESS_TOKEN_IS_EMPTY, BaseErrorCode.ACCESS_TOKEN_IS_EMPTY.getErrorMsg());
        // 与网关 TokenBlackLIstProvider 约定：Hash key = {prefix}:token:blacklist，field = tokenId
        stringRedisUtil.hSet(blacklistProperties.fullKey(), tokenId, UserStatusEnum.LOGOUT.getValue().toString());
    }
}
