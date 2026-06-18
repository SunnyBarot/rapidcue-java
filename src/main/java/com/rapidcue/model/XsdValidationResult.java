package com.rapidcue.model;

public record XsdValidationResult(boolean valid, String message) {
    public static XsdValidationResult success() {
        return new XsdValidationResult(true, "XSD validation passed");
    }

    public static XsdValidationResult failure(String message) {
        return new XsdValidationResult(false, message);
    }
}
