package com.blibli.member;


import com.blibli.member.controller.MemberController;
import com.blibli.member.dto.ApiResponse;
import com.blibli.member.entity.LoginRequest;
import com.blibli.member.entity.LoginResponse;
import com.blibli.member.entity.MemberValidationResponse;
import com.blibli.member.service.JwtService;
import com.blibli.member.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class MemberControllerTest {

    @Mock
    private MemberService memberService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private MemberController memberController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogin_Success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        MemberValidationResponse validationResponse = new MemberValidationResponse(true, "userId123");
        when(memberService.validateLogin(loginRequest)).thenReturn(validationResponse);

        when(jwtService.generateToken("userId123")).thenReturn("mocked-jwt-token");

        var response = memberController.login(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("mocked-jwt-token", response.getBody().getData().getAccessToken());

    }

    @Test
    void testLogin_InvalidCredentials() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("wrong@example.com");
        loginRequest.setPassword("wrongpassword");

        MemberValidationResponse validationResponse = new MemberValidationResponse(false, null);
        when(memberService.validateLogin(loginRequest)).thenReturn(validationResponse);

        ResponseEntity<ApiResponse<LoginResponse>> response = memberController.login(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password", response.getBody().getMessage());

    }
}
