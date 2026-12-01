package com.library.model;

import java.time.LocalDateTime;

public record Book(int id, String isbn, String title, String author, String publisher, String category,
                   Integer publicationYear, int quantity, int availableQuantity, String shelfNumber,
                   LocalDateTime createdAt) {
}
