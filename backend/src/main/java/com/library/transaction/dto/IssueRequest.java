package com.library.transaction.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueRequest {

    @NotNull(message = "bookId is required")
    private Long bookId;

    @NotNull(message = "memberId is required")
    private Long memberId;

    /**
     * Optional. If absent, service defaults to a configured loan period
     * (currently 14 days). When provided, must be in the future.
     */
    @Future(message = "dueDate must be in the future")
    private LocalDate dueDate;
}
