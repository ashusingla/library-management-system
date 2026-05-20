package com.library.book;

import com.library.book.dto.BookRequest;
import com.library.book.dto.BookResponse;
import com.library.exception.BusinessRuleException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private BookRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = BookRequest.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn("978-0132350884")
                .category("Software Engineering")
                .totalCopies(5)
                .availableCopies(5)
                .shelfLocation("A-1")
                .build();
    }

    @Test
    void create_savesBook_whenValid() {
        when(bookRepository.existsByIsbn(validRequest.getIsbn())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BookResponse resp = bookService.create(validRequest);

        assertThat(resp.getId()).isEqualTo(1L);
        assertThat(resp.getTitle()).isEqualTo("Clean Code");
        assertThat(resp.getAvailableCopies()).isEqualTo(5);
    }

    @Test
    void create_throws_whenIsbnDuplicate() {
        when(bookRepository.existsByIsbn(validRequest.getIsbn())).thenReturn(true);

        assertThatThrownBy(() -> bookService.create(validRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void create_throws_whenAvailableExceedsTotal() {
        validRequest.setAvailableCopies(10);
        validRequest.setTotalCopies(5);

        assertThatThrownBy(() -> bookService.create(validRequest))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("cannot exceed totalCopies");
    }

    @Test
    void getById_throws_whenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
