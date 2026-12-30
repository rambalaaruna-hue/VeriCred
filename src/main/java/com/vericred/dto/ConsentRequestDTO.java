package com.vericred.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConsentRequestDTO {

    @NotBlank(message = "Certificate ID is required")
    private String certificateId;
}
