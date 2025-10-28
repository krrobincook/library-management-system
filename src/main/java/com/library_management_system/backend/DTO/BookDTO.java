package com.library_management_system.backend.DTO;
import lombok.Data;
@Data
public class BookDTO {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String description;
    private Integer quantity;
    private Boolean isAvailable;

}
