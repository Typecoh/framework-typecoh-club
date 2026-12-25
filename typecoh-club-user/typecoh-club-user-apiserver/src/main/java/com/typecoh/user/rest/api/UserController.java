package com.typecoh.user.rest.api;

import com.typecoh.common.annotation.PublicApi;
import com.typecoh.common.context.UserContext;
import com.typecoh.common.utils.AssertUtil;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import com.typecoh.model.errorcode.BaseErrorCode;
import com.typecoh.user.api.api.UserApi;
import com.typecoh.user.bizservice.service.api.api.UserApiService;
import com.typecoh.user.dto.req.user.UserLoginReqDTO;
import com.typecoh.user.dto.req.user.UserRegisterReqDTO;
import com.typecoh.user.dto.req.user.UserUpdateReqDTO;
import com.typecoh.user.dto.res.user.UserInfoResDTO;
import com.typecoh.user.dto.res.user.UserLoginResDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Time;
import java.util.Timer;

/**
 * 用户 Controller：只做参数校验、取 UserContext、调用 ApiService、组装返回
 *
 * @author Typecoh
 */
@RestController
@RequestMapping(value = "/api/user", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserApiService userApiService;

    @Override
    @PublicApi
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResult<UserInfoResDTO> register(@Valid @RequestBody UserRegisterReqDTO req) {
        return ApiResult.success(userApiService.register(req));
    }

    @Override
    @PublicApi
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResult<UserLoginResDTO> login(@Valid @RequestBody UserLoginReqDTO req) {
        return ApiResult.success(userApiService.login(req));
    }

    @Override
    @GetMapping("/profile")
    public ApiResult<UserInfoResDTO> profile() throws InterruptedException {
        UserContext userContext = requireUserContext();
        return ApiResult.success(userApiService.profile(userContext.getUserNo()));
    }

    @Override
    @PutMapping(value = "/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResult<VoidResDto> updateProfile(@Valid @RequestBody UserUpdateReqDTO req) {
        UserContext userContext = requireUserContext();
        userApiService.updateProfile(userContext.getUserNo(), req);
        return ApiResult.success(VoidResDto.VOID);
    }

    @Override
    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResult<VoidResDto> logout() {
        UserContext userContext = requireUserContext();
        userApiService.logout(userContext.getTokenId());
        return ApiResult.success(VoidResDto.VOID);
    }

    /**
     * 当前登录用户上下文由网关透传 Header + common 的 UserContextInterceptor 还原。
     */
    private UserContext requireUserContext() {
        UserContext userContext = UserContext.get();
        boolean loggedIn = userContext != null && StringUtils.hasText(userContext.getUserNo());
        AssertUtil.isTrue(loggedIn, BaseErrorCode.USER_NOT_LOGIN, BaseErrorCode.USER_NOT_LOGIN.getErrorMsg());
        return userContext;
    }
}
