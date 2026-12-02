package com.wanshi.forum.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 认证相关请求/响应对象。
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空")
            @Size(min = 3, max = 20, message = "用户名需 3-20 位")
            @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
            String username,

            @NotBlank(message = "密码不能为空")
            @Size(min = 8, max = 32, message = "密码需 8-32 位")
            String password,

            @NotBlank(message = "昵称不能为空")
            @Size(max = 30, message = "昵称不能超过 30 字")
            String nickname) {
    }

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record UserDto(Long id, String username, String nickname, String role) {
    }

    public record AuthResponse(String token, UserDto user) {
    }
}
