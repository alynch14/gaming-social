package com.gamingsocial.dto.request;

import com.gamingsocial.model.enums.BacklogStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserGameRequest {
    // Required only on create, not on update
    private Long gameId;

    @NotNull
    private BacklogStatus status;

    @Min(0)
    private Integer hoursPlayed;

    @Min(1) @Max(10)
    private Integer userRating;

    @Size(max = 1000)
    private String notes;
}
