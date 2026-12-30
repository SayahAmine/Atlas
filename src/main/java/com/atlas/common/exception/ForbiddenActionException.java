package com.atlas.common.exception;



/**
 * Thrown when the acting user doesn't have permission to perform an action.
 * Kept framework-independent for now since full authentication/authorization
 * isn't wired in yet; a global @ControllerAdvice can map this to a 403 later.
 */
public class ForbiddenActionException extends RuntimeException {

    public ForbiddenActionException(String message) {
        super(message);
    }
}