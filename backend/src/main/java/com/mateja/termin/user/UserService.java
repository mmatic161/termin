package com.mateja.termin.user;

import com.mateja.termin.common.exception.NotFoundException;
import com.mateja.termin.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    @Transactional(readOnly = true)
    public UserResponse getById(Long id)
    {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(()->new NotFoundException("User not found"));
    }
}
