package com.framework.exceptions;

/**
 * Thrown when a Page Object fails to interact with an element after
 * exhausting waits/retries. Wrapping the raw Selenium exception keeps
 * stack traces meaningful ("could not click #login-button after 15s")
 * instead of a bare TimeoutException with no page-object context.
 */
public class ElementInteractionException extends FrameworkException {

    public ElementInteractionException(String message, Throwable cause) {
        super(message, cause);
    }
}
