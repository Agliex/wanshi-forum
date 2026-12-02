package com.wanshi.forum.user;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.wanshi.forum.user.AuthDtos.AuthResponse;
import static com.wanshi.forum.user.AuthDtos.LoginRequest;
import static com.wanshi.forum.user.AuthDtos.RegisterRequest;
import static com.wanshi.forum.user.AuthDtos.UserDto;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BizException(ErrorCode.USERNAME_TAKEN);
        }
        if (!request.password().matches(".*[A-Za-z].*") || !request.password().matches(".*\\d.*")) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "密码需同时包含字母和数字");
        }
        User user = new User();
        user.setUsername(username);
        user.setNickname(request.nickname().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        return new AuthResponse(jwtService.issue(user.getUsername(), user.getRole().name()), toDto(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new BizException(ErrorCode.BAD_CREDENTIALS));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BizException(ErrorCode.BAD_CREDENTIALS);
        }
        if (user.getStatus() == UserStatus.BANNED) {
            throw new BizException(ErrorCode.FORBIDDEN, "账号已被封禁");
        }
        return new AuthResponse(jwtService.issue(user.getUsername(), user.getRole().name()), toDto(user));
    }

    @Transactional(readOnly = true)
    public UserDto currentUser(String username) {
        return toDto(requireByUsername(username));
    }

    public User requireByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BizException(ErrorCode.UNAUTHORIZED));
    }

    /**
     * 写操作前校验：账号存在且未被封禁/禁言。
     */
    public User requireActive(String username) {
        User user = requireByUsername(username);
        if (user.getStatus() == UserStatus.BANNED) {
            throw new BizException(ErrorCode.FORBIDDEN, "账号已被封禁");
        }
        if (user.getStatus() == UserStatus.MUTED) {
            throw new BizException(ErrorCode.USER_MUTED);
        }
        return user;
    }

    public User requireAdmin(String username) {
        User user = requireByUsername(username);
        if (user.getRole() != Role.ADMIN) {
            throw new BizException(ErrorCode.FORBIDDEN, "需要管理员权限");
        }
        return user;
    }

    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getNickname(), user.getRole().name());
    }
}
