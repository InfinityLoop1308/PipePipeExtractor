package org.schabi.newpipe.extractor.exceptions;

public class ContentNotSupportedException extends ExtractionException {
    public ContentNotSupportedException(final String message) {
        super(message);
    }

    public ContentNotSupportedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
