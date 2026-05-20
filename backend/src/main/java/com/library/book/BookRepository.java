package com.library.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    /**
     * Free-text search across title/author/isbn/category.
     * `q` may be null → returns everything (paged). Case-insensitive LIKE.
     *
     * For larger catalogs, replace with a full-text index or external search
     * (Elasticsearch / OpenSearch). The query is intentionally simple so the
     * indexes defined on the entity actually help.
     */
    @Query("""
           select b from Book b
           where (:q is null or :q = ''
                  or lower(b.title)    like lower(concat('%', :q, '%'))
                  or lower(b.author)   like lower(concat('%', :q, '%'))
                  or lower(b.isbn)     like lower(concat('%', :q, '%'))
                  or lower(b.category) like lower(concat('%', :q, '%')))
           """)
    Page<Book> search(@Param("q") String q, Pageable pageable);
}
