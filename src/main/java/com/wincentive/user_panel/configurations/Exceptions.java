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
}
