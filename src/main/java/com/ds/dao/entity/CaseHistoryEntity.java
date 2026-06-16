package com.ds.dao.entity;

import lombok.*;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "case_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CaseHistoryEntity {
    @Id
    private Long id;

    private Long caseId;

    private Long sponsorId;

    private String sponsorName;

    private String sponsorType;

    private String applyTime;

    private String result;

}
