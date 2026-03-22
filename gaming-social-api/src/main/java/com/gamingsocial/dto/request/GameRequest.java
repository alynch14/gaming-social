package com.gamingsocial.dto.request;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GameRequest {
    @NotBlank
    private String title;
    private String genre;
    private String platform;
    private String coverImageUrl;
    private String description;
    private Integer releaseYear;
    private String developer;
    private String publisher;
}
