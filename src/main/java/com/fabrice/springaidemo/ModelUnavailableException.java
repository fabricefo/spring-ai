package com.fabrice.springaidemo;

public class ModelUnavailableException extends RuntimeException {
    public ModelUnavailableException() { super("Définissez OPENAI_API_KEY pour activer le chat."); }
}