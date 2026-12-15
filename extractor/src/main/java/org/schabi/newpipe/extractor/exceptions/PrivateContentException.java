package org.schabi.newpipe.extractor.exceptions;

public class PrivateContentException extends AccessRestrictedException {
    public PrivateContentException(final String message) {
        super(message);
    }

    public PrivateContentException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
