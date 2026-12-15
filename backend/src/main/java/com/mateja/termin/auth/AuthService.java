package com.mateja.termin.auth;

import com.mateja.termin.auth.dto.AuthResponse;
import com.mateja.termin.auth.dto.LoginRequest;
import com.mateja.termin.auth.dto.RegisterRequest;
import com.mateja.termin.common.exception.ConflictException;
import com.mateja.termin.common.exception.InvalidCredentialsException;
import com.mateja.termin.common.exception.InvalidRefreshTokenException;
import com.mateja.termin.user.AuthProvider;
import com.mateja.termin.user.User;
import com.mateja.termin.user.UserRepository;
import com.mateja.termin.user.dto.UserResponse;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public UserResponse register(RegisterRequest request)
    {
        String email=request.email().trim().toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(email)){
            throw new ConflictException("Email already exists");
        }

        User user=new User();
        user.setEmail(email);
        user.setName(request.name().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.accountType().toRole());
        user.setProvider(AuthProvider.LOCAL);

        return UserResponse.from(userRepository.save(user));

    }

    @Transactional
    public AuthTokens login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .filter(u -> u.getPasswordHash() != null)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        return tokensFor(user, refreshTokenService.issue(user));
    }
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthTokens refresh(String refreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(refreshToken);
        return tokensFor(rotation.user(), rotation.refreshToken());
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken != null) {
            refreshTokenService.revoke(refreshToken);
        }
    }

    private AuthTokens tokensFor(User user,String refreshToken) {
        String accessToken=jwtService.generateAccessToken(user);
        AuthResponse response=AuthResponse.bearer(accessToken,jwtService.accessTokenTtlSeconds(),UserResponse.from(user));
        return new AuthTokens(response,refreshToken);
    }
    private String normalizeEmail(String email)
    {
        return email.trim().toLowerCase(Locale.ROOT);
    }

}
