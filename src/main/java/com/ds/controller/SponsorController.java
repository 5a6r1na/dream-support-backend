package com.ds.controller;

import com.ds.controller.vo.request.SponsorRequest;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.SponsorResponse;
import com.ds.service.SponsorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Sponsor management endpoints. Authority gates mirror the case controller:
 *   READ-class   → SPONSOR_MANAGEMENT_READ
 *   WRITE-class  → SPONSOR_MANAGEMENT_WRITE
 *   DELETE-class → SPONSOR_MANAGEMENT_DELETE
 */
@RestController
@RequestMapping("/api/sponsor")
public class SponsorController {

    @Autowired
    private SponsorService sponsorService;

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_READ')")
    @PostMapping("/querySponsorProjects")
    public ApiBaseResponse<List<SponsorResponse>> querySponsorProjects() {
        return sponsorService.querySponsorProjects();
    }

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_WRITE')")
    @PostMapping("/createSponsorProject")
    public ApiBaseResponse<SponsorResponse> createSponsorProject(
            @RequestPart("file") MultipartFile file,
            @RequestPart("name") String name,
            @RequestPart("organization") String organization,
            @RequestPart("type") String type,
            @RequestPart("url") String url,
            @RequestPart("memo") String memo) {
        return sponsorService.createSponsorProject(file, name, organization, type, url, memo);
    }

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_WRITE')")
    @PostMapping("/updateSponsorProject")
    public ApiBaseResponse<SponsorResponse> updateSponsorProject(@RequestBody SponsorRequest request) {
        return sponsorService.updateSponsorProject(request);
    }

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_WRITE')")
    @PostMapping("/updateSponsorProjectFile")
    public ApiBaseResponse<SponsorResponse> updateSponsorProjectFile(
            @RequestPart("file") MultipartFile file,
            @RequestPart("id") String id) {
        return sponsorService.updateSponsorProjectFile(file, id);
    }

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_DELETE')")
    @PostMapping("/deleteSponsorProjects")
    public ApiBaseResponse<SponsorResponse> deleteSponsorProjects(@RequestBody SponsorRequest reqBody) {
        return sponsorService.deleteSponsorProjects(reqBody);
    }

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_READ')")
    @PostMapping("/querySponsorSuccessRate")
    public ApiBaseResponse<List<SponsorResponse>> querySponsorSuccessRate(@RequestBody SponsorRequest reqBody) {
        return sponsorService.querySponsorSuccessRate(reqBody);
    }

    @PreAuthorize("hasAuthority('SPONSOR_MANAGEMENT_READ')")
    @PostMapping("/downloadOriginalApplication")
    public ResponseEntity<byte[]> downloadOriginalApplication(@RequestBody SponsorRequest request) {
        return sponsorService.downloadOriginalApplication(request);
    }
}
