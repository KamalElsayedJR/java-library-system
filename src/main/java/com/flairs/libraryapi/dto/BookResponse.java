package com.flairs.libraryapi.dto;

import java.io.Serializable;

// TODO 2: the cache stores this in Redis with Java serialization. The record implements Serializable.
public record BookResponse(Long id, String title, String isbn, int year, int copies, Long authorId, String authorName) implements Serializable {
}
