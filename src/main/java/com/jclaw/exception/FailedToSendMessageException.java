package com.jclaw.exception;

public class FailedToSendMessageException extends RuntimeException {
    private final String message;

    public FailedToSendMessageException(String message) {
        super(message);
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
