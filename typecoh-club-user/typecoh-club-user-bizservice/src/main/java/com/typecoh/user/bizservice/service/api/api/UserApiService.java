package com.typecoh.user.bizservice.service.api.api;

import com.typecoh.user.dto.req.user.UserLoginReqDTO;
import com.typecoh.user.dto.req.user.UserRegisterReqDTO;
import com.typecoh.user.dto.req.user.UserUpdateReqDTO;
import com.typecoh.user.dto.res.user.UserInfoResDTO;
import com.typecoh.user.dto.res.user.UserLoginResDTO;

/**
 * 用户应用服务：用例编排
 *
 * @author Typecoh
 */
public interface UserApiService {

    UserInfoResDTO register(UserRegisterReqDTO req);

    UserLoginResDTO login(UserLoginReqDTO req);

    UserInfoResDTO profile(String userNo);

    void updateProfile(String userNo, UserUpdateReqDTO req);

    void logout(String tokenId);
}
