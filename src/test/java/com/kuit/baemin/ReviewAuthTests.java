package com.kuit.baemin;

import com.kuit.baemin.auth.JwtProvider;
import com.kuit.baemin.domain.Restaurant.Restaurant;
import com.kuit.baemin.domain.Restaurant.RestaurantStatus;
import com.kuit.baemin.domain.member.Member;
import com.kuit.baemin.domain.member.MemberStatus;
import com.kuit.baemin.domain.review.Review;
import com.kuit.baemin.repository.MemberRepository;
import com.kuit.baemin.repository.RestaurantRepository;
import com.kuit.baemin.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReviewAuthTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    private String url;
    private String ownerAuth;
    private String otherAuth;
    private Long reviewId;

    private Member saveMember(String email, String phone) {
        return memberRepository.save(
                Member.builder()
                        .email(email)
                        .phoneNumber(phone)
                        .password("unused")
                        .status(MemberStatus.ACTIVE)
                        .build()
        );
    }

    @BeforeEach
    void setUp() {

        // 1. 회원 두 명 생성
        Member owner = saveMember(
                "owner@example.com", "010-1111-1111");

        Member other = saveMember(
                "other@example.com", "010-2222-2222");

        // 2. 식당 생성
        Restaurant restaurant = restaurantRepository.save(
                Restaurant.builder()
                        .name("테스트 식당")
                        .address("서울")
                        .status(RestaurantStatus.ACTIVE)
                        .build()
        );

        // 3. 회원 A가 작성한 리뷰 생성
        Review review = reviewRepository.save(
                Review.builder()
                        .member(owner)
                        .restaurant(restaurant)
                        .content("맛있어요")
                        .rating(4)
                        .build()
        );

        // 4. 리뷰 ID 및 요청 URL 저장
        reviewId = review.getId();
        url = "/reviews/" + reviewId;

        // 5. 회원별 JWT 생성
        ownerAuth = "Bearer " +
                jwtProvider.createAccessToken(owner.getId());

        otherAuth = "Bearer " +
                jwtProvider.createAccessToken(other.getId());
    }

    @Test
    void deleteWithoutTokenReturns401() throws Exception {

        mvc.perform(delete(url))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON401"));
    }

    @Test
    void otherCannotDelete() throws Exception {

        mvc.perform(delete(url)
                        .header("Authorization", otherAuth))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COMMON403"));

        assertTrue(reviewRepository.existsById(reviewId));
    }

    @Test
    void ownerCanDelete() throws Exception {

        mvc.perform(delete(url)
                        .header("Authorization", ownerAuth))
                .andExpect(status().isOk());

        assertFalse(reviewRepository.existsById(reviewId));
    }

    @Test
    void otherCannotUpdate() throws Exception {

        mvc.perform(patch(url)
                        .header("Authorization", otherAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "rating": 5
                            }
                            """))
                .andExpect(status().isForbidden());

        assertEquals(
                4,
                reviewRepository.findById(reviewId)
                        .orElseThrow()
                        .getRating()
        );
    }

    @Test
    void ownerCanUpdate() throws Exception {

        mvc.perform(patch(url)
                        .header("Authorization", ownerAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "rating": 5
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.rating").value(5));
    }
}