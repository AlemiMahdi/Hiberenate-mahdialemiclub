package com.mahdi.service;

import com.mahdi.entity.Member;
import com.mahdi.repository.MemberRepository;
import com.mahdi.exceptions.MemberNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        memberService = new MemberService(memberRepository);
    }

    @Test
    @DisplayName("Test 1: Skapa medlem - ska spara och returnera medlem")
    void testAddMember_ShouldSaveAndReturnMember() {
        String name = "Test Member";
        Member.MemberLevel level = Member.MemberLevel.STANDARD;

        Member expectedMember = new Member(name, level);
        when(memberRepository.save(any(Member.class))).thenReturn(expectedMember);

        when(memberRepository.save(any(Member.class))).thenReturn(expectedMember);

        Member result = memberService.addMember(name, level);

        assertNotNull(result);
        assertEquals(name, result.getName());
        assertEquals(level, result.getLevel());
        verify(memberRepository, times(1)).save(any(Member.class));

    }

    @Test
    @DisplayName("Test 2: Hitta medlem - ska kasta exception när medlem inte finns")
    void testFindMemberById_WhenNotExists_ShouldThrowException() {

        Long memberId = 999L;
        when(memberRepository.findById(memberId)).thenReturn(null);

        MemberNotFoundException exception = assertThrows(
                MemberNotFoundException.class,
                () -> memberService.findMemberById(memberId));

        assertTrue(exception.getMessage().contains("999"));
        verify(memberRepository, times(1)).findById(memberId);
    }

    @Test
    @DisplayName("Test 3: Sök medlemmar - ska returnera matchade medlemmar")
    void testSearchMembersByName_ShouldReturnMatchingMember() {

        String searchTerm = "alice";
        Member member1 = new Member("Alice Andersson", Member.MemberLevel.STANDARD);
        Member member2 = new Member("Alice Bergström", Member.MemberLevel.PREMIUM);
        List<Member> expectedMembers = Arrays.asList(member1, member2);

        when(memberRepository.searchByName(searchTerm)).thenReturn(expectedMembers);

        List<Member> result = memberService.searchMembersByName(searchTerm);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(memberRepository, times(1)).searchByName(searchTerm);

    }

}
