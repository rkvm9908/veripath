package com.veripath.provider.gemini;

public class GeminiProviderException extends RuntimeException {

    public enum Reason {
        DISABLED,
        CONFIGURATION_ERROR,
        TIMEOUT,
        QUOTA_EXCEEDED,
        PROVIDER_UNAVAILABLE,
        INVALID_RESPONSE
    }

    private final Reason reason;

    public GeminiProviderException(
            Reason reason,
            String message
    ) {
        super(message);
        this.reason = reason;
    }

    public GeminiProviderException(
            Reason reason,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }

    public static GeminiProviderException invalidResponse() {
        return new GeminiProviderException(
                Reason.INVALID_RESPONSE,
                "The AI provider returned an invalid response."
        );
    }
}