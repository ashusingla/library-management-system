package com.library.member;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);

    @Query("""
           select m from Member m
           where (:q is null or :q = ''
                  or lower(m.name)  like lower(concat('%', :q, '%'))
                  or lower(m.email) like lower(concat('%', :q, '%')))
           """)
    Page<Member> search(@Param("q") String q, Pageable pageable);
}
