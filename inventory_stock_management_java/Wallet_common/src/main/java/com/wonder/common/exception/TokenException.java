package com.wonder.common.exception;

import com.wonder.common.utils.MessageUtils;

public class TokenException  extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TokenException() {}

    public TokenException(String message) {
        super(MessageUtils.message(message));
    }
}