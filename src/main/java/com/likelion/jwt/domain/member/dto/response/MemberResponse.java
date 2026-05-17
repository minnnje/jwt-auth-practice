package com.likelion.jwt.domain.member.dto.response;

import com.likelion.jwt.domain.member.entity.Member;
import lombok.Getter;

@Getter
public class MemberResponse {

    private final Long id;
    private final String username;
    private final String role;

    public MemberResponse(Member member) {
        this.id = member.getId();
        this.username = member.getUsername();
        this.role = member.getRole();
    }
}
