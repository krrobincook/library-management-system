package com.library_management_system.backend.DTO;
import lombok.Data;
@Data
public class BookDTO {
    private String title;
    private String author;
    private String isbn;
    private Integer quantity;
    private String description;
    private Boolean isAvailable;
}
