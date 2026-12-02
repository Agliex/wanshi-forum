package com.wanshi.forum.user;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.wanshi.forum.user.AuthDtos.AuthResponse;
import static com.wanshi.forum.user.AuthDtos.LoginRequest;
import static com.wanshi.forum.user.AuthDtos.RegisterRequest;
import static com.wanshi.forum.user.AuthDtos.UserDto;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return authService.currentUser(authentication.getName());
    }
}
