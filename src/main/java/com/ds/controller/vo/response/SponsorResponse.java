package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SponsorResponse {

    @Setter
    @Getter
    @JsonProperty("id")
    private Long id;

    @Setter
    @Getter
    @JsonProperty("name")
    private String name;

    @Setter
    @Getter
    @JsonProperty("organization")
    private String organization;

    @Setter
    @Getter
    @JsonProperty("type")
    private String type;

    @Setter
    @Getter
    @JsonProperty("url")
    private String url;

    @Setter
    @Getter
    @JsonProperty("memo")
    private String memo;

    @Setter
    @Getter
    @JsonProperty("filepath")
    private String filepath;

    @Setter
    @Getter
    @JsonProperty("successRate")
    private String successRate;
}
