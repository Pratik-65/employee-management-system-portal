package com.pratik.ems.exception;

/**
 * Thrown by the service layer when a business rule fails for one specific form field,
 * so the controller can show the message next to that field.
 */
public class FormFieldException extends RuntimeException {

    private final String field;

    public FormFieldException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
