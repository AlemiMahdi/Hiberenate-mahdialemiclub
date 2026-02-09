package com.mahdi.repository;

import com.mahdi.entity.Member;
import com.mahdi.util.HibernateUtil;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MemberRepository Integerationtester")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MemberRepositoryIntegerationTest {

    private static MemberRepository memberRepository;

    @BeforeAll
    static void setUpAll() {
        // Jag intierar hibernate och repository
        memberRepository = new MemberRepositoryImpl();
    }

    @AfterAll
    static void tearDownAll() {
        // Man stänger hibernate här
        HibernateUtil.shutdown();
    }

    @BeforeEach
    void setUp() {
        // innan varje test så rensas databasen
        cleanDatabase();
    }

    @Test
    @Order(1)
    @DisplayName("Integrationtest 1: Spara och hämta medlem från databas")
    void testSaveAndFindMember_ShouldPersistToDatabase() {

        Member member = new Member("Test Person", Member.MemberLevel.STANDARD);
        Member saveMember = memberRepository.save(member);
        Member foundMember = memberRepository.findById(saveMember.getId());

        assertNotNull(saveMember.getId(), "ID ska genereeras av Hibernate");
        assertNotNull(foundMember, "Medlem ska finnas i databasen");
        assertEquals("Test Person", foundMember.getName());
        assertEquals(Member.MemberLevel.STANDARD, foundMember.getLevel());
    }

    @Test
    @Order(2)
    @DisplayName("Integerationstest 2: Sök medlemmar efter namn i databas")
    void testSearchByName_ShouldFindMatchingMembers() {
        memberRepository.save(new Member("Mahdi Alemi", Member.MemberLevel.STUDENT));
        memberRepository.save(new Member("Tomas Wigell", Member.MemberLevel.PREMIUM));
        memberRepository.save(new Member("Tomas Lööf", Member.MemberLevel.STANDARD));

        List<Member> results = memberRepository.searchByName("Tomas");

        assertNotNull(results);
        assertEquals(2, results.size(), "Den borde hitta 2st medlemmar som innehåller namn 'Tomas'.");
        assertTrue(results.stream().allMatch(m -> m.getName().contains("Tomas")));
    }

    private void cleanDatabase() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.createMutationQuery("DELETE FROM Rental").executeUpdate();
            session.createMutationQuery("DELETE FROM Camera").executeUpdate();
            session.createMutationQuery("DELETE FROM Drone").executeUpdate();
            session.createMutationQuery("DELETE FROM GoPro").executeUpdate();
            session.createMutationQuery("DELETE FROM Member").executeUpdate();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();

        } finally {
            session.close();
        }
    }

}