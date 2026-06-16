package com.example.teamminsu.auth.service;

import com.example.teamminsu.auth.common.JwtTokenProvider;
import com.example.teamminsu.auth.dto.GoogleTokenResponseDto;
import com.example.teamminsu.auth.dto.GoogleUserInfoResponseDto;
import com.example.teamminsu.auth.dto.SocialLoginResponseDto;
import com.example.teamminsu.auth.enums.Role;
import com.example.teamminsu.entity.Student;
import com.example.teamminsu.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    private final StudentRepository studentRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${google.client-id}")
    private String clientId;

    @Value("${google.client-secret}")
    private String clientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;

    @Value("${google.token-uri}")
    private String tokenUri;

    @Value("${google.user-info-uri}")
    private String userInfoUri;

    public SocialLoginResponseDto googleLogin(String code) {
        String googleAccessToken = getGoogleAccessToken(code);
        GoogleUserInfoResponseDto userInfo = getGoogleUserInfo(googleAccessToken);
        return loginOrSignup(userInfo);
    }

    private String getGoogleAccessToken(String code) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("redirect_uri", redirectUri);
        body.add("code", code);

        System.out.println("google clientId = " + clientId);
        System.out.println("google redirectUri = " + redirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<GoogleTokenResponseDto> response = restTemplate.postForEntity(
                tokenUri,
                request,
                GoogleTokenResponseDto.class
        );

        return response.getBody().getAccess_token();
    }

    private GoogleUserInfoResponseDto getGoogleUserInfo(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<GoogleUserInfoResponseDto> response = restTemplate.exchange(
                userInfoUri,
                HttpMethod.GET,
                request,
                GoogleUserInfoResponseDto.class
        );

        GoogleUserInfoResponseDto body = response.getBody();

        System.out.println("google userInfo id = " + (body != null ? body.getId() : null));
        System.out.println("google userInfo email = " + (body != null ? body.getEmail() : null));
        System.out.println("google userInfo name = " + (body != null ? body.getName() : null));

        return body;
    }

    private SocialLoginResponseDto loginOrSignup(GoogleUserInfoResponseDto userInfo) {
        String provider = "GOOGLE";
        String providerId = userInfo.getId();

        String email = (userInfo.getEmail() != null && !userInfo.getEmail().isBlank())
                ? userInfo.getEmail()
                : "google_" + providerId + "@google.local";

        String nickname = (userInfo.getName() != null) ? userInfo.getName() : "구글사용자";

        String finalEmail = email;
        String finalNickname = nickname;

        return studentRepository.findByProviderAndProviderId(provider, providerId)
                .map(student -> {
                    String jwt = jwtTokenProvider.generateToken(student);
                    return new SocialLoginResponseDto(student.getName(), jwt, false);
                })
                .orElseGet(() -> {
                    Student newStudent = new Student();
                    newStudent.setName(finalNickname);
                    newStudent.setEmail(finalEmail);
                    newStudent.setStudentNumber("GOOGLE_" + providerId);
                    newStudent.setAge(0);
                    newStudent.setMajor("미정");
                    newStudent.setRole(Role.STUDENT);
                    newStudent.setProvider(provider);
                    newStudent.setProviderId(providerId);
                    newStudent.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));

                    Student savedStudent = studentRepository.save(newStudent);
                    String jwt = jwtTokenProvider.generateToken(savedStudent);

                    return new SocialLoginResponseDto(savedStudent.getName(), jwt, true);
                });
    }
}