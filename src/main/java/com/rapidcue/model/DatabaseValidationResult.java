package com.rapidcue.model;

public record DatabaseValidationResult(boolean valid, String message) {
    public static DatabaseValidationResult success() {
        return new DatabaseValidationResult(true, "Database validation passed");
    }

    public static DatabaseValidationResult failure(String message) {
        return new DatabaseValidationResult(false, message);
    }
}
