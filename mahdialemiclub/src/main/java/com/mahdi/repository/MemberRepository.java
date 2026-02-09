package com.mahdi.repository;

import com.mahdi.entity.Member;
import java.util.List;

public interface MemberRepository {
    Member save(Member member);

    Member findById(Long id);

    List<Member> findAll();

    List<Member> searchByName(String name);

    Member update(Member member);

    void delete(Long id);
}