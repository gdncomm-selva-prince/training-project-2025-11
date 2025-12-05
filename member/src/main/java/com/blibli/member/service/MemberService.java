package com.blibli.member.service;

import com.blibli.member.dto.MemberDTO;
import com.blibli.member.dto.RegisterDTO;
import com.blibli.member.entity.LoginRequest;
import com.blibli.member.entity.MemberEntity;
import com.blibli.member.entity.MemberValidationRequest;
import com.blibli.member.entity.MemberValidationResponse;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface MemberService {
    MemberDTO register(RegisterDTO registerDTO);
    void generateBulkMembers(int count);
    Optional<MemberEntity> findByUserId(String userId);
    MemberValidationResponse validateLogin(LoginRequest memberValidationRequest);
}
