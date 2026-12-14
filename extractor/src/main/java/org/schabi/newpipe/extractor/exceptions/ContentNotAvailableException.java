package org.schabi.newpipe.extractor.exceptions;

/** The service identifies the requested content as unavailable, not just a failed request. */
public class ContentNotAvailableException extends ExtractionException {
    public ContentNotAvailableException(final String message) {
        super(message);
    }

    public ContentNotAvailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
