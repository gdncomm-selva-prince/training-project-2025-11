package com.blibli.member.service.impl;

import com.blibli.member.dto.MemberDTO;
import com.blibli.member.dto.RegisterDTO;
import com.blibli.member.entity.LoginRequest;
import com.blibli.member.entity.MemberEntity;
import com.blibli.member.entity.MemberValidationRequest;
import com.blibli.member.entity.MemberValidationResponse;
import com.blibli.member.exception.UserAlreadyExistsException;
import com.blibli.member.repo.MemberRepo;
import com.blibli.member.service.MemberService;
import jakarta.persistence.GenerationType;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class MemberServiceImpl implements MemberService {

    @Autowired
    private MemberRepo memberRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final SecureRandom random = new SecureRandom();


    @Override
    public MemberDTO register(RegisterDTO registerDTO) {
        if(memberRepo.existsByEmail(registerDTO.getEmail())){
            throw new UserAlreadyExistsException("Member already exists");
        }
        MemberEntity memberEntity =new MemberEntity();
        BeanUtils.copyProperties(registerDTO,memberEntity);
        memberEntity.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        memberEntity.setUpdatedAt(Instant.now());
        memberEntity.setUserId(String.valueOf(100000 + new Random().nextInt(900000)));

        memberEntity=memberRepo.save(memberEntity);

        MemberDTO memberDTO1 =new MemberDTO();
        BeanUtils.copyProperties(memberEntity,memberDTO1);

        return memberDTO1;
    }


    @Override
    public void generateBulkMembers(int count) {

        if (memberRepo.count() > 0) {
            System.out.println("Members already exist. Skipping seeding.");
            return;
        }

        System.out.println("Seeding "+count+" members...");

        long baseId = 100000;

        for (int i = 1; i <= count; i++) {
            MemberEntity memberEntity = new MemberEntity();

            memberEntity.setEmail("user" + i + "@example.com");
            memberEntity.setPassword(passwordEncoder.encode("password123"));
            memberEntity.setFirstname("User" + i);
            memberEntity.setLastname("Test");
            memberEntity.setUpdatedAt(Instant.now());
            memberEntity.setUserId(String.valueOf(baseId + i));


            memberRepo.save(memberEntity);
        }

        System.out.println(count+" members seeded successfully!");
    }

    @Override
    public Optional<MemberEntity> findByUserId(String userId) {
        MemberEntity memberEntity=memberRepo.findByUserId(userId);
        return Optional.ofNullable(memberEntity);
    }

    @Override
    public MemberValidationResponse validateLogin(LoginRequest memberValidationRequest) {

        MemberEntity member = memberRepo.findByEmail(memberValidationRequest.getEmail())
                .orElse(null);

        if (member == null) {
            return new MemberValidationResponse(false, null);
        }

        boolean passwordMatch = BCrypt.checkpw(
                memberValidationRequest.getPassword(),
                member.getPassword()
        );

        if (!passwordMatch) {
            return new MemberValidationResponse(false, null);
        }

        return new MemberValidationResponse(true, member.getUserId());
    }

}
