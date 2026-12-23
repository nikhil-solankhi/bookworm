package com.bookworm.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Object identifier) {
        super("RESOURCE_NOT_FOUND", resource + " not found for identifier: " + identifier, HttpStatus.NOT_FOUND);
    }
}
