package com.example.teamminsu.controller;


import com.example.teamminsu.auth.dto.SocialLoginResponseDto;
import com.example.teamminsu.auth.service.GoogleOAuthService;
import com.example.teamminsu.auth.service.KakaoOAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
@RequestMapping
public class OAuthController {

    private final KakaoOAuthService kakaoOAuthService;
    private final GoogleOAuthService googleOAuthService;

    @Value("${kakao.client-id}")
    private String clientId;

    @Value("${kakao.redirect-uri}")
    private String redirectUri;

    @Value("${google.client-id}")
    private String googleClientId;

    @Value("${google.redirect-uri}")
    private String googleRedirectUri;

    @GetMapping("/login-page")
    public String loginPage(Model model) {
        String kakaoLoginUrl = "https://kauth.kakao.com/oauth/authorize"
                + "?response_type=code"
                + "&client_id=" + clientId
                + "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);

        String googleLoginUrl = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?response_type=code"
                + "&client_id=" + googleClientId
                + "&redirect_uri=" + URLEncoder.encode(googleRedirectUri, StandardCharsets.UTF_8)
                + "&scope=email profile";

        model.addAttribute("kakaoLoginUrl", kakaoLoginUrl);
        model.addAttribute("googleLoginUrl", googleLoginUrl);
        return "login-page";
    }

    @GetMapping("/api/v1/auth/kakao/callback-page")
    public String kakaoCallbackPage(@RequestParam String code, Model model) {
        SocialLoginResponseDto response = kakaoOAuthService.kakaoLogin(code);

        model.addAttribute("name", response.getName());
        model.addAttribute("accessToken", response.getAccessToken());
        model.addAttribute("isNewUser", response.isNewUser());

        return "login-success";
    }

    @GetMapping("/api/v1/auth/google/callback-page")
    public String googleCallbackPage(@RequestParam String code, Model model) {
        SocialLoginResponseDto response = googleOAuthService.googleLogin(code);

        model.addAttribute("name", response.getName());
        model.addAttribute("accessToken", response.getAccessToken());
        model.addAttribute("isNewUser", response.isNewUser());

        return "login-success";
    }
}
