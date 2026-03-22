package com.gamingsocial.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class GameSubmissionRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @Size(max = 100)
    private String genre;

    @Size(max = 200)
    private String platform;

    @Size(max = 150)
    private String developer;

    @Size(max = 150)
    private String publisher;

    @Min(1970) @Max(2030)
    private Integer releaseYear;

    @Size(max = 500)
    private String coverImageUrl;

    @Size(max = 2000)
    private String description;
}
