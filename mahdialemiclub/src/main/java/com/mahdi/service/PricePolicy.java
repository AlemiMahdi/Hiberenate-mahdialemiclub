package com.mahdi.service;

public interface PricePolicy {
    double calculatePrice(double basePrice, int days);
}
