package com.jobayer.springbootlibrary.requestmodels;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewRequest {

    @DecimalMin("0.5")
    @DecimalMax("5.0")
    private double rating;

    @NotNull
    private Long bookId;

    @Size(max = 2000)
    private String reviewDescription;
}
