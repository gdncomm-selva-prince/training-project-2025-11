package com.blibli.member.controller;

import com.blibli.member.dto.ApiResponse;
import com.blibli.member.dto.MemberDTO;
import com.blibli.member.dto.RegisterDTO;
import com.blibli.member.entity.*;
import com.blibli.member.service.JwtService;
import com.blibli.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @Autowired
    private JwtService jwtService;


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<MemberDTO>> register(@Valid @RequestBody RegisterDTO dto) {
        MemberDTO saved = memberService.register(dto);
        ApiResponse<MemberDTO> response = ApiResponse.ok("User registered successfully", saved);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest dto) {

        MemberValidationResponse resp = memberService.validateLogin(dto);

        if (!resp.isValid()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid email or password"));
        }

        String accessToken = jwtService.generateToken(resp.getUserId());

        LoginResponse response = new LoginResponse(accessToken);

        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }
}
