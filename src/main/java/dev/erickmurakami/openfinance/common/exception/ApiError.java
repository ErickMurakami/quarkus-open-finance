package dev.erickmurakami.openfinance.common.exception;

public record ApiError(
        int status,
        String error,
        String message) {
}
