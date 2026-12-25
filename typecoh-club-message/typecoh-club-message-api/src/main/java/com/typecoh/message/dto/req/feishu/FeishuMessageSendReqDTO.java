package com.typecoh.message.dto.req.feishu;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 飞书消息发送请求
 *
 * @author Typecoh
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "飞书消息发送请求")
public class FeishuMessageSendReqDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "会话ID不能为空")
    @Schema(description = "飞书会话ID（chat_id）或接收人 open_id")
    private String chatId;

    @Schema(description = "消息类型，如 text / markdown，默认 text")
    private String msgType;

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容")
    private String content;
}
