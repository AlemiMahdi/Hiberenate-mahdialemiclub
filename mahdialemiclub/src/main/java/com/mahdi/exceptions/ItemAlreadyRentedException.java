package com.mahdi.exceptions;

public class ItemAlreadyRentedException extends RuntimeException {
    public ItemAlreadyRentedException(String messsage) {
        super(messsage);
    }
}