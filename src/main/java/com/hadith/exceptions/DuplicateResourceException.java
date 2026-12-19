package com.hadith.exceptions;

import java.util.List;

public class DuplicateResourceException extends RuntimeException {

    private final List<String> errors;

    public DuplicateResourceException(String message){
        super(message);
        this.errors = List.of(message);
    }

    public DuplicateResourceException(List<String> errors) {
        super(String.join(", ", errors));
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
