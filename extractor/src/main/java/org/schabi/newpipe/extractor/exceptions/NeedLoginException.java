package org.schabi.newpipe.extractor.exceptions;

public class NeedLoginException extends AccessRestrictedException {

    public NeedLoginException(String message) {
        super(message);
    }

    public NeedLoginException(String message, Throwable cause) {
        super(message, cause);
    }
}
