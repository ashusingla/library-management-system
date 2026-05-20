package com.library.transaction;

import com.library.book.Book;
import com.library.book.BookService;
import com.library.exception.BusinessRuleException;
import com.library.member.Member;
import com.library.member.MemberService;
import com.library.member.MemberStatus;
import com.library.transaction.dto.IssueRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private BookService bookService;
    @Mock private MemberService memberService;

    @InjectMocks private TransactionService transactionService;

    private Book book;
    private Member member;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(transactionService, "defaultLoanDays", 14);

        book = Book.builder()
                .id(1L).title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").totalCopies(2).availableCopies(2).build();

        member = Member.builder()
                .id(10L).name("Ashu").email("ashu@example.com")
                .status(MemberStatus.ACTIVE).build();
    }

    @Test
    void issue_throws_whenNoAvailableCopies() {
        book.setAvailableCopies(0);
        when(bookService.getOrThrow(1L)).thenReturn(book);
        when(memberService.getOrThrow(10L)).thenReturn(member);

        assertThatThrownBy(() -> transactionService.issue(
                IssueRequest.builder().bookId(1L).memberId(10L).build()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("No available copies");
    }

    @Test
    void issue_throws_whenMemberInactive() {
        member.setStatus(MemberStatus.INACTIVE);
        when(bookService.getOrThrow(1L)).thenReturn(book);
        when(memberService.getOrThrow(10L)).thenReturn(member);

        assertThatThrownBy(() -> transactionService.issue(
                IssueRequest.builder().bookId(1L).memberId(10L).build()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("not active");
    }

    @Test
    void issue_throws_whenMemberAlreadyHasActiveLoanForSameBook() {
        when(bookService.getOrThrow(1L)).thenReturn(book);
        when(memberService.getOrThrow(10L)).thenReturn(member);
        when(transactionRepository.findFirstByMemberIdAndBookIdAndStatus(10L, 1L, TransactionStatus.ISSUED))
                .thenReturn(Optional.of(Transaction.builder().id(99L).build()));

        assertThatThrownBy(() -> transactionService.issue(
                IssueRequest.builder().bookId(1L).memberId(10L).build()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already has an active loan");
    }

    @Test
    void issue_decrementsStockAndDefaultsDueDate_whenValid() {
        when(bookService.getOrThrow(1L)).thenReturn(book);
        when(memberService.getOrThrow(10L)).thenReturn(member);
        when(transactionRepository.findFirstByMemberIdAndBookIdAndStatus(10L, 1L, TransactionStatus.ISSUED))
                .thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(100L);
            return t;
        });

        var resp = transactionService.issue(IssueRequest.builder().bookId(1L).memberId(10L).build());

        // stock decremented
        assert book.getAvailableCopies() == 1;
        // dueDate defaulted to today + 14
        assert resp.getDueDate().equals(LocalDate.now().plusDays(14));
        assert resp.getStatus() == TransactionStatus.ISSUED;
    }

    @Test
    void returnBook_throws_whenAlreadyReturned() {
        Transaction tx = Transaction.builder()
                .id(50L).book(book).member(member)
                .status(TransactionStatus.RETURNED)
                .returnedAt(java.time.Instant.now())
                .build();
        when(transactionRepository.findById(50L)).thenReturn(Optional.of(tx));

        assertThatThrownBy(() -> transactionService.returnBook(50L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already been returned");
    }

    @Test
    void returnBook_incrementsStockAndMarksReturned_whenValid() {
        book.setAvailableCopies(0);
        Transaction tx = Transaction.builder()
                .id(50L).book(book).member(member)
                .status(TransactionStatus.ISSUED).build();
        when(transactionRepository.findById(50L)).thenReturn(Optional.of(tx));

        var resp = transactionService.returnBook(50L);

        assert book.getAvailableCopies() == 1;
        assert tx.getReturnedAt() != null;
        assert resp.getStatus() == TransactionStatus.RETURNED;
    }
}
