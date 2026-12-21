package com.jobayer.springbootlibrary.requestmodels;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddBookRequest {

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotBlank
    @Size(max = 255)
    private String author;

    private String description;

    @Min(1)
    @Max(1000)
    private int copies;

    @Size(max = 100)
    private String category;

    private String img;
}
