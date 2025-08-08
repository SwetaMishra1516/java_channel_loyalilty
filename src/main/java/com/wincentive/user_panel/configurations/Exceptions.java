package com.wincentive.user_panel.configurations;

public class Exceptions {
    public static class DecryptionException extends RuntimeException {
        public DecryptionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public static class KeyGenerationException extends RuntimeException {

        public KeyGenerationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public static class FieldAssignmentException extends RuntimeException {
        public FieldAssignmentException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public static class EncryptionException extends RuntimeException {
        public EncryptionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    private Exceptions(){

    }
    public static class ExternalServiceCallException extends RuntimeException {
        public ExternalServiceCallException(String message) {
            super(message);
        }

        public ExternalServiceCallException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
