package com.blibli.member.repo;

import com.blibli.member.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MemberRepo extends JpaRepository<MemberEntity, UUID> {
    boolean existsByEmail(String email);
    MemberEntity findByUserId(String userId);
    Optional<MemberEntity> findByEmail(String email);

}
