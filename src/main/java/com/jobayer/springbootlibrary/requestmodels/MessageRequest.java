package com.jobayer.springbootlibrary.requestmodels;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What a user may send when asking the library a question (not the whole Message entity). */
public record MessageRequest(@NotBlank @Size(max = 255) String title,
                             @NotBlank @Size(max = 2000) String question) {
}
