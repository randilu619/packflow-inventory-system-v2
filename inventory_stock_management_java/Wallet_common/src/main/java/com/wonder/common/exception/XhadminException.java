package com.wonder.common.exception;

import com.wonder.common.utils.MessageUtils;

public class XhadminException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public XhadminException() {}

    public XhadminException(String message) {
        super(MessageUtils.message(message));
    }
}
