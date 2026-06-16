package com.ds.dao.entity;

import jakarta.persistence.Column;
import lombok.*;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "case_entity")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CaseEntity {
    @Id
    private Long id;

    private Long sponsorId;

    private String lastName;

    private String firstName;

    private String fullName;

    private String gender;

    private String birthYear;

    private String birthYearROC;

    private String birthMonth;

    private String birthDay;

    private String mobileNum;

    private String landlineNum;

    private String officeNum;

    private String residence;

    private String caseType;

    private String familyIncome;

    private String incomeSource;

    private String cohabitants;

    private String healthStatus;

    @Column(columnDefinition = "TEXT")
    private String situationDescription;
    @Column(columnDefinition = "TEXT")
    private String needs;
    @Column(columnDefinition = "TEXT")
    private String treatment;



}


