package com.mahdi.service;

import com.mahdi.entity.Member;
import com.mahdi.repository.MemberRepository;
import com.mahdi.exceptions.MemberNotFoundException;
import java.util.stream.Collectors;

import java.util.List;

public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member addMember(String name, Member.MemberLevel level) {

        Member member = new Member(name, level);

        return memberRepository.save(member);
    }

    public Member findMemberById(Long id) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            throw new MemberNotFoundException("Medlem med ID " + id + " finns ej.");
        }
        return member;
    }

    public List<Member> searchMembersByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return memberRepository.findAll();
        }
        return memberRepository.searchByName(name);
    }

    public Member updateMember(Long id, String newName, Member.MemberLevel newLevel) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            throw new MemberNotFoundException("Medlem med ID " + id + " finns ej.");
        }

        member.setName(newName);
        member.setLevel(newLevel);

        return memberRepository.update(member);
    }

    public boolean removeMember(Long id) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            return false;
        }

        memberRepository.delete(id);
        return true;
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public List<Member> getMemberRentalHistory(Long memberId) {
        Member member = findMemberById(memberId);
        return member.getRentalHistory().stream()
                .map(rental -> rental.getMember())
                .distinct()
                .collect(Collectors.toList());
    }
}