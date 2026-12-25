package com.typecoh.user.api.api;

import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.api.response.VoidResDto;
import com.typecoh.user.dto.req.user.UserLoginReqDTO;
import com.typecoh.user.dto.req.user.UserRegisterReqDTO;
import com.typecoh.user.dto.req.user.UserUpdateReqDTO;
import com.typecoh.user.dto.res.user.UserInfoResDTO;
import com.typecoh.user.dto.res.user.UserLoginResDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 用户 API 契约
 *
 * @author Typecoh
 */
@Tag(name = "用户")
public interface UserApi {

    @Operation(summary = "注册", description = "手机号 + 密码注册（公开接口，网关白名单放行）")
    ApiResult<UserInfoResDTO> register(@Parameter(description = "注册信息") @RequestBody UserRegisterReqDTO req);

    @Operation(summary = "登录", description = "手机号 + 密码登录，返回 RS256 JWT（公开接口，网关白名单放行）")
    ApiResult<UserLoginResDTO> login(@Parameter(description = "登录信息") @RequestBody UserLoginReqDTO req);

    @Operation(summary = "获取个人信息", description = "从网关透传的 Header 还原 UserContext 后查询")
    ApiResult<UserInfoResDTO> profile() throws InterruptedException;

    @Operation(summary = "修改个人信息", description = "修改昵称/邮箱/简介/头像")
    ApiResult<VoidResDto> updateProfile(@Parameter(description = "修改信息") @RequestBody UserUpdateReqDTO req);

    @Operation(summary = "退出登录", description = "将当前 Token 的 jti 写入网关黑名单")
    ApiResult<VoidResDto> logout();
}
