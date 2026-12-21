package com.jobayer.springbootlibrary.requestmodels;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminQuestionRequest {

    @NotNull
    private Long id;

    @NotBlank
    private String response;
}
