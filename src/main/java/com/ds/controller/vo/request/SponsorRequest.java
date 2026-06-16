package com.ds.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Schema(description = "請求物件!")
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder


public class SponsorRequest {
    private Long sponsorId;
    // Getter and Setters
    @Getter
    private List<Long> sponsorIds;
    private Long caseId;
    private String name;
    private String organization;
    private String type;
    private String url;
    private String memo;
    private MultipartFile file;

}
