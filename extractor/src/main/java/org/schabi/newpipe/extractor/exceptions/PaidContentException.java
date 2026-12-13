package org.schabi.newpipe.extractor.exceptions;

public class PaidContentException extends AccessRestrictedException {
    public PaidContentException(final String message) {
        super(message);
    }

    public PaidContentException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
