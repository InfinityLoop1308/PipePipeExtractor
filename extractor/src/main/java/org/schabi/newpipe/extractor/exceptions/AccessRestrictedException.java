package org.schabi.newpipe.extractor.exceptions;

/** The service restricts access to existing content for the current viewer. */
public class AccessRestrictedException extends ExtractionException {
    public AccessRestrictedException(final String message) {
        super(message);
    }

    public AccessRestrictedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
