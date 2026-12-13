package org.schabi.newpipe.extractor.exceptions;

/** A required capability of the local runtime is unavailable. */
public class EnvironmentException extends ExtractionException {
    public EnvironmentException(final String message) {
        super(message);
    }

    public EnvironmentException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
