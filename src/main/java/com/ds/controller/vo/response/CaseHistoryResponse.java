package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CaseHistoryResponse {

    @Setter
    @Getter
    @JsonProperty("id")
    private Long id;

    @Setter
    @Getter
    @JsonProperty("caseId")
    private Long caseId;

    @Setter
    @Getter
    @JsonProperty("sponsorId")
    private Long sponsorId;

    @Setter
    @Getter
    @JsonProperty("sponsorName")
    private String sponsorName;

    @Setter
    @Getter
    @JsonProperty("sponsorType")
    private String sponsorType;

    @Setter
    @Getter
    @JsonProperty("applyTime")
    private String applyTime;

    @Setter
    @Getter
    @JsonProperty("result")
    private String result;

}
