package com.ds.controller;

import java.util.List;

import com.ds.controller.vo.request.CaseHistoryRequest;
import com.ds.controller.vo.request.CaseRequest;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.CaseHistoryResponse;
import com.ds.controller.vo.response.CaseResponse;
import com.ds.service.CaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

/**
 * Case management endpoints. Authorities required per operation:
 *   READ-class   → CASE_MANAGEMENT_READ
 *   WRITE-class  → CASE_MANAGEMENT_WRITE
 *   DELETE-class → CASE_MANAGEMENT_DELETE
 *
 * Authorities are populated from the user's permission_group at login time
 * (see MyUserDetailsService). CORS is configured globally in SecurityConfig.
 */
@RestController
@RequestMapping(path = "/api/case", produces = {
        MediaType.APPLICATION_JSON_VALUE,
        MediaType.MULTIPART_FORM_DATA_VALUE
})
public class CaseController {

    @Autowired
    private CaseService caseService;

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_READ')")
    @PostMapping("/queryCases")
    public ApiBaseResponse<List<CaseResponse>> queryCases() {
        return caseService.queryCases();
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_WRITE')")
    @PostMapping("/createCaseProfile")
    public ApiBaseResponse<CaseResponse> createCaseProfile(@RequestBody CaseRequest request) {
        return caseService.createCaseProfile(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_READ')")
    @PostMapping("/getCaseProfile")
    public ApiBaseResponse<CaseResponse> getCaseProfile(@RequestBody CaseRequest request) {
        return caseService.getCaseProfile(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_WRITE')")
    @PostMapping("/updateCaseProfile")
    public ApiBaseResponse<CaseResponse> updateCaseProfile(@RequestBody CaseRequest request) {
        return caseService.updateCaseProfile(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_DELETE')")
    @PostMapping("/deleteCaseProfile")
    public ApiBaseResponse<CaseResponse> deleteCaseProfile(@RequestBody(required = true) CaseRequest reqBody) {
        return caseService.deleteCaseProfile(reqBody);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_READ')")
    @PostMapping("/getCaseBackground")
    public ApiBaseResponse<CaseResponse> getCaseBackground(@RequestBody CaseRequest request) {
        return caseService.getCaseBackground(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_WRITE')")
    @PostMapping("/updateCaseBackground")
    public ApiBaseResponse<CaseResponse> updateCaseBackground(@RequestBody CaseRequest request) {
        return caseService.updateCaseBackground(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_WRITE')")
    @PostMapping("/createCaseHistory")
    public ApiBaseResponse<CaseHistoryResponse> createCaseHistory(@RequestBody CaseHistoryRequest request) {
        return caseService.createCaseHistory(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_READ')")
    @PostMapping("/getCaseHistory")
    public ApiBaseResponse<List<CaseHistoryResponse>> getCaseHistory(@RequestBody CaseHistoryRequest request) {
        return caseService.getCaseHistory(request);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_DELETE')")
    @PostMapping("/deleteCaseHistories")
    public ApiBaseResponse<CaseHistoryResponse> deleteCaseHistories(@RequestBody CaseHistoryRequest reqBody) {
        return caseService.deleteCaseHistories(reqBody);
    }

    @PreAuthorize("hasAuthority('CASE_MANAGEMENT_READ')")
    @PostMapping("/downloadCaseApplications")
    public ResponseEntity<byte[]> downloadCaseApplications(@RequestBody CaseRequest request) {
        return caseService.downloadCaseApplications(request);
    }
}
