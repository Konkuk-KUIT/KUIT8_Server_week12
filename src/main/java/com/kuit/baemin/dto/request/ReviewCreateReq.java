package com.kuit.baemin.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class ReviewCreateReq {


    @NotBlank(message = "content는 필수입니다.")
    @Size(max = 500, message = "리뷰는 500자 이하여야 합니다.")
    private String content;

    @NotNull(message = "rating는 필수입니다.")
    @Min(value = 1, message = "별점은 1점 이상이어야 합니다.")
    @Max(value = 5, message = "별점은 5점 이하여야 합니다.")
    private Integer rating;
}
