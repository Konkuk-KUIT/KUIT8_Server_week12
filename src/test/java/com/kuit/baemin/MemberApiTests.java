package com.kuit.baemin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberApiTests {
    @Autowired
    private MockMvc mvc;

    @Test
    void invalidSignupReturns400() throws Exception {
        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON400"));
    }

    @Test
    void getMyInfoWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/members/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON401"));
    }

    @Test
    void signupLoginAndDuplicateSignup() throws Exception {
        String signup = """
                {"email":"demo@example.com","password":"practice123","phoneNumber":"010-1234-5678"}
                """;
        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(signup))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result").isNumber());
        mvc.perform(post("/members/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"demo@example.com","password":"practice123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.accessToken").isString())
                .andExpect(jsonPath("$.result.tokenType").value("Bearer"));
        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(signup))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MEMBER409"));
    }
}
