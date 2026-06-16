package com.ds.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Schema(description = "請求物件!")
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder

public class CaseHistoryRequest {
    private String caseId;
    private String sponsorId;
    private String caseName;
    private String sponsorName;
    private String sponsorType;
    private String applyTime;
    private String result;
    // Getter and Setters
    @Getter
    public List<Long> historyIds;
}
