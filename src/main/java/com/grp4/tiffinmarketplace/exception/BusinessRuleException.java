package com.grp4.tiffinmarketplace.exception;

/**
 * Thrown for expected business-rule violations, e.g. ordering from a cook
 * outside your delivery radius, or ordering more than the available quantity.
 * Mapped to HTTP 400 by GlobalExceptionHandler.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
