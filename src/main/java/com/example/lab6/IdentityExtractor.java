package com.example.lab6;
@FunctionalInterface
public interface IdentityExtractor<T> {
    String extract(T item);
}
