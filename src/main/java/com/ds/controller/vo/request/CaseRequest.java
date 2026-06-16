package com.ds.controller.vo.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Schema(description = "請求物件!")
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder

public class CaseRequest {
    private String caseId;
    private String sponsorId;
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
    private String caseType;
    private String familyIncome;
    private String incomeSource;
    private String cohabitants;
    private String healthStatus;
    private String situationDescription;
    private String needs;
    private String treatment;
}
