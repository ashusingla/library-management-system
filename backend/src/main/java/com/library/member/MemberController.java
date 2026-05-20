package com.library.member;

import com.library.common.PagedResponse;
import com.library.member.dto.MemberRequest;
import com.library.member.dto.MemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Members", description = "Member management")
@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "List and search members (paged)")
    @GetMapping
    public PagedResponse<MemberResponse> list(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return memberService.search(q, pageable);
    }

    @Operation(summary = "Get a member by id")
    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return memberService.getById(id);
    }

    @Operation(summary = "Create a new member")
    @PostMapping
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest req) {
        MemberResponse created = memberService.create(req);
        return ResponseEntity
                .created(URI.create("/api/v1/members/" + created.getId()))
                .body(created);
    }

    @Operation(summary = "Update an existing member")
    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberRequest req) {
        return memberService.update(id, req);
    }

    @Operation(summary = "Activate a member")
    @PostMapping("/{id}/activate")
    public MemberResponse activate(@PathVariable Long id) {
        return memberService.setStatus(id, MemberStatus.ACTIVE);
    }

    @Operation(summary = "Deactivate a member")
    @PostMapping("/{id}/deactivate")
    public MemberResponse deactivate(@PathVariable Long id) {
        return memberService.setStatus(id, MemberStatus.INACTIVE);
    }
}
