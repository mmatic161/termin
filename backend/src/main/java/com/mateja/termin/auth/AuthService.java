package com.mateja.termin.auth;

import com.mateja.termin.auth.dto.RegisterRequest;
import com.mateja.termin.common.exception.ConflictException;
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

}
