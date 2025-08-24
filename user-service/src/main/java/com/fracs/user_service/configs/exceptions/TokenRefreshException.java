package com.fracs.user_service.configs.exceptions;

import java.io.Serial;

public class TokenRefreshException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public TokenRefreshException(String token, String message) {
        super(String.format("Không thể làm mới token [%s]: %s", token, message));
    }
}
