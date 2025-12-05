package com.blibli.member.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberDTO {

    private String userId;
    private String email;
    private String firstname;
    private String lastname;
}
