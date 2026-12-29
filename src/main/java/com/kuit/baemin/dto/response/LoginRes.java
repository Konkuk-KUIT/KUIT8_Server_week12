package com.kuit.baemin.dto.response;

public record LoginRes(
        String accessToken,
        String tokenType
) {
}
