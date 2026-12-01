package com.example.yaho.configuration.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    INVALID_MENU_UPDATE(HttpStatus.BAD_REQUEST, "\uba54\ub274 \uc218\uc815 \uc815\ubcf4\uac00 \uc62c\ubc14\ub974\uc9c0 \uc54a\uc2b5\ub2c8\ub2e4."),
    INVALID_MENU_CATEGORY(HttpStatus.BAD_REQUEST, "\uce74\ud14c\uace0\ub9ac \uc218\uc815 \uc815\ubcf4\uac00 \uc62c\ubc14\ub974\uc9c0 \uc54a\uc2b5\ub2c8\ub2e4."),
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "\uba54\ub274\ub97c \ucc3e\uc744 \uc218 \uc5c6\uc2b5\ub2c8\ub2e4."),
    STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "\ub9e4\uc7a5\uc744 \ucc3e\uc744 \uc218 \uc5c6\uc2b5\ub2c8\ub2e4."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "\uc0ac\uc6a9\uc790\ub97c \ucc3e\uc744 \uc218 \uc5c6\uc2b5\ub2c8\ub2e4."),
    CART_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "\uc7a5\ubc14\uad6c\ub2c8 \ud56d\ubaa9\uc744 \ucc3e\uc744 \uc218 \uc5c6\uc2b5\ub2c8\ub2e4."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "\uad8c\ud55c\uc774 \uc5c6\uc2b5\ub2c8\ub2e4."),
    MENU_STORE_MISMATCH(HttpStatus.BAD_REQUEST, "\uba54\ub274\uc640 \ub9e4\uc7a5 \uc815\ubcf4\uac00 \uc77c\uce58\ud558\uc9c0 \uc54a\uc2b5\ub2c8\ub2e4."),
    INVALID_MENU_OPTION(HttpStatus.BAD_REQUEST, "\uc874\uc7ac\ud558\uc9c0 \uc54a\ub294 \uc635\uc158\uc774 \ud3ec\ud568\ub418\uc5b4 \uc788\uc2b5\ub2c8\ub2e4."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "\uc11c\ubc84 \ub0b4\ubd80 \uc624\ub958\uac00 \ubc1c\uc0dd\ud588\uc2b5\ub2c8\ub2e4.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
