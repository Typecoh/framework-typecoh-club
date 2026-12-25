package com.typecoh.message.dto.req.sms;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 验证码发送请求
 *
 * @author Typecoh
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "验证码发送请求")
public class VerifyCodeSendReqDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "手机号不能为空")
    @Schema(description = "手机号")
    private String phone;

    @NotBlank(message = "场景不能为空")
    @Schema(description = "使用场景，如 REGISTER / LOGIN / RESET_PASSWORD")
    private String scene;

    @Schema(description = "验证码内容，为空时由服务端生成（当前仅展示）")
    private String code;
}
