package com.gamingsocial.dto.request;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @Size(max = 500)
    private String bio;

    @Size(max = 50)
    private String gamerTag;

    private String avatarUrl;
}
