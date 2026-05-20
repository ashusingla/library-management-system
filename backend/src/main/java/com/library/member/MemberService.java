package com.library.member;

import com.library.common.PagedResponse;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.member.dto.MemberMapper;
import com.library.member.dto.MemberRequest;
import com.library.member.dto.MemberResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public MemberResponse create(MemberRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (memberRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A member with email '%s' already exists".formatted(email));
        }
        Member saved = memberRepository.save(MemberMapper.toEntity(req));
        log.info("Created member id={} email={}", saved.getId(), saved.getEmail());
        return MemberMapper.toResponse(saved);
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest req) {
        Member member = getOrThrow(id);

        String newEmail = req.getEmail().trim().toLowerCase();
        if (!member.getEmail().equals(newEmail) && memberRepository.existsByEmail(newEmail)) {
            throw new DuplicateResourceException("A member with email '%s' already exists".formatted(newEmail));
        }

        MemberMapper.updateEntity(member, req);
        log.info("Updated member id={}", id);
        return MemberMapper.toResponse(member);
    }

    /**
     * Status change is a separate endpoint from update — it's a different
     * conceptual operation (lifecycle vs. profile edit) and keeping it
     * separate avoids accidental status flips during profile saves.
     */
    @Transactional
    public MemberResponse setStatus(Long id, MemberStatus status) {
        Member member = getOrThrow(id);
        member.setStatus(status);
        log.info("Set member id={} status={}", id, status);
        return MemberMapper.toResponse(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(Long id) {
        return MemberMapper.toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PagedResponse<MemberResponse> search(String q, Pageable pageable) {
        Page<MemberResponse> page = memberRepository.search(q, pageable).map(MemberMapper::toResponse);
        return PagedResponse.from(page);
    }

    /** Package-private — used by TransactionService. */
    public Member getOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Member", id));
    }
}
