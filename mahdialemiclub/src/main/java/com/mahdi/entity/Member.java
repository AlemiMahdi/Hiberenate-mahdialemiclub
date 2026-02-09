package com.mahdi.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_level", nullable = false)
    private MemberLevel level;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Rental> rentalHistory = new ArrayList<>();

    public enum MemberLevel {
        STANDARD, STUDENT, PREMIUM
    }

    protected Member() {
    }

    public Member(String name, MemberLevel level) {
        this.name = name;
        this.level = level;
    }

    public void addRentalToHistory(Rental rental) {
        rentalHistory.add(rental);
        rental.setMember(this);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MemberLevel getLevel() {
        return level;
    }

    public void setLevel(MemberLevel level) {
        this.level = level;
    }

    public List<Rental> getRentalHistory() {
        return new ArrayList<>(rentalHistory);
    }

}