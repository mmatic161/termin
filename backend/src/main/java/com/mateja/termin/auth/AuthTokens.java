package com.mateja.termin.auth;

import com.mateja.termin.auth.dto.AuthResponse;

public record AuthTokens(
        AuthResponse response, String refreshToken
) {
}
