package com.framework.exceptions;

/**
 * Base unchecked exception for framework-level failures (config, driver
 * setup, element interaction) so tests can distinguish "the framework
 * broke" from "the application under test failed an assertion".
 */
public class FrameworkException extends RuntimeException {

    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
