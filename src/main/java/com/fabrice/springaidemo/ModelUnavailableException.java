package com.fabrice.springaidemo;

public class ModelUnavailableException extends RuntimeException {
    public ModelUnavailableException() { super("Définissez GEMINI_API_KEY pour activer le chat."); }
}