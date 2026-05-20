package com.library.member.dto;

import com.library.member.Member;
import com.library.member.MemberStatus;

public final class MemberMapper {

    private MemberMapper() {}

    public static Member toEntity(MemberRequest req) {
        return Member.builder()
                .name(req.getName().trim())
                .email(req.getEmail().trim().toLowerCase())
                .status(MemberStatus.ACTIVE)
                .build();
    }

    public static void updateEntity(Member m, MemberRequest req) {
        m.setName(req.getName().trim());
        m.setEmail(req.getEmail().trim().toLowerCase());
    }

    public static MemberResponse toResponse(Member m) {
        return MemberResponse.builder()
                .id(m.getId())
                .name(m.getName())
                .email(m.getEmail())
                .status(m.getStatus())
                .createdAt(m.getCreatedAt())
                .updatedAt(m.getUpdatedAt())
                .build();
    }
}
