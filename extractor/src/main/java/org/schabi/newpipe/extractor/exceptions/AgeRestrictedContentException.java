package org.schabi.newpipe.extractor.exceptions;

public class AgeRestrictedContentException extends AccessRestrictedException {
    public AgeRestrictedContentException(final String message) {
        super(message);
    }

    public AgeRestrictedContentException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
