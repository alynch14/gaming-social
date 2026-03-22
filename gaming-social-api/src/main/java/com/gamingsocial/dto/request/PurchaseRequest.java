package com.gamingsocial.dto.request;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PurchaseRequest {
    @Size(max = 1000)
    private String buyerMessage;
}
