package org.reflux.util;

public class ServiceProblems {
    public static class ServiceDownException extends RuntimeException {
        public ServiceDownException(String message) {
            super(message);
        }
    }

    public static class ServiceDeniedException extends RuntimeException {
        public ServiceDeniedException(String message) {
            super(message);
        }
    }
}
