package com.likelion.jwt.domain.member.controller;

import com.likelion.jwt.domain.member.dto.response.MemberResponse;
import com.likelion.jwt.domain.member.entity.Member;
import com.likelion.jwt.domain.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {

    private final MemberRepository memberRepository;

    @GetMapping
    public ResponseEntity<List<MemberResponse>> getMembers(@AuthenticationPrincipal UserDetails userDetails) {
        Member loginMember = memberRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        if (!"ROLE_ADMIN".equals(loginMember.getRole())) {
            throw new AccessDeniedException("관리자만 접근할 수 있습니다.");
        }

        List<MemberResponse> members = memberRepository.findAll()
                .stream()
                .map(MemberResponse::new)
                .toList();

        return ResponseEntity.ok(members);
    }
}
