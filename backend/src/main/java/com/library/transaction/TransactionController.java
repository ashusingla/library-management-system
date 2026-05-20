package com.library.transaction;

import com.library.common.PagedResponse;
import com.library.transaction.dto.IssueRequest;
import com.library.transaction.dto.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Transactions", description = "Issue and return workflow + history")
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(summary = "Issue a book to a member")
    @PostMapping("/issue")
    public ResponseEntity<TransactionResponse> issue(@Valid @RequestBody IssueRequest req) {
        TransactionResponse created = transactionService.issue(req);
        return ResponseEntity
                .created(URI.create("/api/v1/transactions/" + created.getId()))
                .body(created);
    }

    @Operation(summary = "Return a previously issued book")
    @PostMapping("/{id}/return")
    public TransactionResponse returnBook(@PathVariable Long id) {
        return transactionService.returnBook(id);
    }

    @Operation(summary = "Get a transaction by id")
    @GetMapping("/{id}")
    public TransactionResponse get(@PathVariable Long id) {
        return transactionService.getById(id);
    }

    @Operation(summary = "List transactions; optional filter by memberId or bookId")
    @GetMapping
    public PagedResponse<TransactionResponse> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long bookId,
            @PageableDefault(size = 20) Pageable pageable) {
        return transactionService.list(memberId, bookId, pageable);
    }
}
