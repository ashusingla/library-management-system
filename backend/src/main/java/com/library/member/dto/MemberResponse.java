package com.library.member.dto;

import com.library.member.MemberStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class MemberResponse {
    private final Long id;
    private final String name;
    private final String email;
    private final MemberStatus status;
    private final Instant createdAt;
    private final Instant updatedAt;
}
