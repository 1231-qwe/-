package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户新增/修改DTO
 *
 * @author archive-system
 */
@Data
@Schema(description = "用户参数")
public class UserDTO {

    @Schema(description = "用户ID（修改时必填）")
    private Long userId;

    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名")
    private String username;

    @Schema(description = "密码（新增时必填）")
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    @Schema(description = "真实姓名")
    private String realName;

    @NotNull(message = "角色ID不能为空")
    @Schema(description = "角色ID")
    private Integer roleId;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "状态：1-启用，0-禁用")
    private Integer status;
}
