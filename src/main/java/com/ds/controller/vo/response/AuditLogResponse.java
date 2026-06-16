package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/** Shape returned by /api/system/account/queryAuditLog. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("actorUsername")
    private String actorUsername;

    @JsonProperty("action")
    private String action;

    @JsonProperty("targetType")
    private String targetType;

    @JsonProperty("targetId")
    private Long targetId;

    @JsonProperty("targetLabel")
    private String targetLabel;

    @JsonProperty("payload")
    private String payload;

    @JsonProperty("createdAt")
    private OffsetDateTime createdAt;
}
