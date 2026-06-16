package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CaseResponse {

    @Setter
    @Getter
    @JsonProperty("id")
    private Long id;

    @Setter
    @Getter
    @JsonProperty("lastName")
    private String lastName;

    @Setter
    @Getter
    @JsonProperty("firstName")
    private String firstName;

    @Setter
    @Getter
    @JsonProperty("fullName")
    private String fullName;

    @Setter
    @Getter
    @JsonProperty("gender")
    private String gender;

    @Setter
    @Getter
    @JsonProperty("birthYear")
    private String birthYear;

    @Setter
    @Getter
    @JsonProperty("birthYearROC")
    private String birthYearROC;

    @Setter
    @Getter
    @JsonProperty("birthMonth")
    private String birthMonth;

    @Setter
    @Getter
    @JsonProperty("birthDay")
    private String birthDay;

    @Setter
    @Getter
    @JsonProperty("mobileNum")
    private String mobileNum;

    @Setter
    @Getter
    @JsonProperty("landlineNum")
    private String landlineNum;

    @Setter
    @Getter
    @JsonProperty("officeNum")
    private String officeNum;

    @Setter
    @Getter
    @JsonProperty("residence")
    private String residence;

    @Getter
    @Setter
    @JsonProperty("caseType")
    private String caseType;

    @Getter
    @Setter
    @JsonProperty("familyIncome")
    private String familyIncome;

    @Getter
    @Setter
    @JsonProperty("incomeSource")
    private String incomeSource;

    @Getter
    @Setter
    @JsonProperty("cohabitants")
    private String cohabitants;

    @Getter
    @Setter
    @JsonProperty("healthStatus")
    private String healthStatus;

    @Getter
    @Setter
    @JsonProperty("situationDescription")
    private String situationDescription;

    @Getter
    @Setter
    @JsonProperty("needs")
    private String needs;

    @Getter
    @Setter
    @JsonProperty("treatment")
    private String treatment;
}
