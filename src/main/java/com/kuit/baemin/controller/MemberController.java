package com.kuit.baemin.controller;

import com.kuit.baemin.auth.LoginMember;
import com.kuit.baemin.common.dto.ApiResponse;
import com.kuit.baemin.dto.request.LoginReq;
import com.kuit.baemin.dto.request.SignUpReq;
import com.kuit.baemin.dto.response.LoginRes;
import com.kuit.baemin.dto.response.MemberRes;
import com.kuit.baemin.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    /**
     * POST /members — 회원 가입
     */
    @PostMapping
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ApiResponse<Long> signUp(@Valid @RequestBody SignUpReq req) {
        return ApiResponse.of(memberService.signUp(req));
    }

    /**
     * POST /members/login — 로그인
     */
    @PostMapping("/login")
    public ApiResponse<LoginRes> login(@Valid @RequestBody LoginReq req) {
        return ApiResponse.of(memberService.login(req));
    }

    /**
     * GET /members/me — 로그인 회원 본인 정보 조회
     */
    @GetMapping("/me")
    public ApiResponse<MemberRes> getMember(@LoginMember Long memberId) {
        return ApiResponse.of(memberService.getMember(memberId));
    }
}
