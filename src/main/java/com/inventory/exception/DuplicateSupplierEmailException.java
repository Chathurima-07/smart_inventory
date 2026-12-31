package com.inventory.exception;

public class DuplicateSupplierEmailException extends RuntimeException {

    public DuplicateSupplierEmailException(String email) {
        super("Supplier with email already exists: " + email);
    }
}
