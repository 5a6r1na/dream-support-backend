package com.ds.service;

import com.ds.controller.vo.request.CaseHistoryRequest;
import com.ds.controller.vo.request.CaseRequest;
import com.ds.controller.vo.request.SponsorRequest;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.CaseHistoryResponse;
import com.ds.controller.vo.response.CaseResponse;
import com.ds.controller.vo.response.SponsorResponse;
import com.ds.dao.CaseDao;
import com.ds.dao.SponsorDao;
import com.ds.dao.entity.CaseEntity;
import com.ds.dao.entity.CaseHistoryEntity;
import com.ds.dao.entity.SponsorEntity;
import com.ds.enums.SystemMsgCode;
import com.ds.utils.DocumentUtils;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CaseService {

    @Autowired
    private CaseDao caseDao;

    @Autowired
    private SponsorDao sponsorDao;

    @Autowired
    private com.ds.utils.TemplatePaths templatePaths;


    /**
     * [METHOD]: queryCases() retrieves ACTIVE cases from the database
     *
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<List<CaseResponse>> queryCases() {
        try {
            // [STEP]: Fetch data from the database
            List<CaseEntity> caseEntities = caseDao.getActiveCases();

            // [STEP]: Convert CaseEntity to CaseResponse
            List<CaseResponse> caseList = caseEntities.stream()
                    .map(entity -> CaseResponse.builder()
                            .id(entity.getId())
//                            .lastName(entity.getLastName())
//                            .firstName(entity.getFirstName())
                            .fullName(entity.getFullName())
//                            .gender(entity.getGender())
//                            .birthYear(entity.getBirthYear())
//                            .birthYearROC(entity.getBirthYearROC())
//                            .birthMonth(entity.getBirthMonth())
//                            .birthDay(entity.getBirthDay())
//                            .mobileNum(entity.getMobileNum())
//                            .landlineNum(entity.getLandlineNum())
//                            .officeNum(entity.getOfficeNum())
                            .caseType(entity.getCaseType())
                            .build()
                    )
                    .collect(Collectors.toList());
            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    caseList);
        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.E01010,
                    "查詢失敗",
                    null);
        }
    }


    /**
     * [METHOD]: createCaseProfile() creates a new case profile
     *
     * @param reqBody SponsorRequest containing case profile details.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseResponse> createCaseProfile(CaseRequest reqBody) {
        try {
            // [STEP]: Create CaseEntity using the provided input data
            CaseEntity readyToInsertCaseEntity = CaseEntity.builder()
                    .lastName(reqBody.getLastName())
                    .firstName(reqBody.getFirstName())
                    .fullName(reqBody.getFullName())
                    .caseType(reqBody.getCaseType())
                    .build();

            // [STEP]: Insert case profile into the database
            caseDao.createCaseProfile(readyToInsertCaseEntity);

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.S01010,
                    "新增成功",
                    null);

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.E01010,
                    "新增失敗",
                    null);
        }
    }


    /**
     * [METHOD]: getCaseProfile() retrieves case profile by case ID
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseResponse> getCaseProfile(CaseRequest reqBody) {
        try {
            // [STEP]: Convert the caseId from the request body into a Long
            Long id = Long.valueOf(reqBody.getCaseId());

            // [STEP]: Fetch data from the database by caseId
            CaseEntity caseEntity = caseDao.getCaseProfileById(id);

            // [CASE]: If case profile NOT found, return NULL response
            if (caseEntity == null) {
                return new ApiBaseResponse<>(
                        HttpStatus.valueOf(404),
                        SystemMsgCode.E01010,
                        "案件未找到",
                        null);
            }

            // [STEP]: Convert CaseEntity to CaseResponse.
            CaseResponse caseResponse = CaseResponse.builder()
                    .id(caseEntity.getId())
                    .lastName(caseEntity.getLastName())
                    .firstName(caseEntity.getFirstName())
                    .fullName(caseEntity.getFullName())
                    .gender(caseEntity.getGender())
                    .birthYear(caseEntity.getBirthYear())
                    .birthYearROC(caseEntity.getBirthYearROC())
                    .birthMonth(caseEntity.getBirthMonth())
                    .birthDay(caseEntity.getBirthDay())
                    .mobileNum(caseEntity.getMobileNum())
                    .landlineNum(caseEntity.getLandlineNum())
                    .officeNum(caseEntity.getOfficeNum())
                    .residence(caseEntity.getResidence())
                    .caseType(caseEntity.getCaseType())
                    .build();

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    caseResponse);

        } catch (Exception e) {
            e.printStackTrace();
        // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(500),
                    SystemMsgCode.E01010,
                    "查詢失敗",
                    null);
        }
    }


    /**
     * [METHOD]: updateCaseProfile() update case profile by case ID
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseResponse> updateCaseProfile(CaseRequest reqBody) {

        try {
            // [STEP]: Retrieves data from request and build CaseEntity.
            CaseEntity readyToUpdateCaseEntity = CaseEntity.builder()
                    .id(Long.valueOf(reqBody.getCaseId()))
                    .lastName(reqBody.getLastName())
                    .firstName(reqBody.getFirstName())
                    .fullName(reqBody.getFullName())
                    .gender(reqBody.getGender())
                    .birthYear(reqBody.getBirthYear())
                    .birthYearROC(reqBody.getBirthYearROC())
                    .birthMonth(reqBody.getBirthMonth())
                    .birthDay(reqBody.getBirthDay())
                    .mobileNum(reqBody.getMobileNum())
                    .landlineNum(reqBody.getLandlineNum())
                    .officeNum(reqBody.getOfficeNum())
                    .caseType(reqBody.getCaseType())
                    .build();


            // [STEP]: Update case profile into the database.
            caseDao.updateCaseProfile(readyToUpdateCaseEntity);

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "更新成功",
                    null);
        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                SystemMsgCode.E01010,
                "更新失敗",
                null);
        }
    }


    /**
     * [METHOD]: deleteCaseProfile() delete case profile by case ID
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseResponse> deleteCaseProfile(CaseRequest reqBody) {
        try {
            // [STEP]: Get caseId from request.
            Long caseId = Long.valueOf(reqBody.getCaseId());

            // [STEP]: Delete case profile in the database
            caseDao.deleteCaseProfile(caseId);

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "刪除成功",
                    null);
        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.E01010,
                    "刪除失敗",
                    null);
        }
    }

    /**
     * [METHOD]: getCaseBackground() retrieves case profile by case ID
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseResponse> getCaseBackground(CaseRequest reqBody) {
        try {
            // [STEP]: Convert the caseId from the request body into a Long
            Long id = Long.valueOf(reqBody.getCaseId());

            // [STEP]: Fetch data from the database by caseId
            CaseEntity caseEntity = caseDao.getCaseBackgroundById(id);

            // [CASE]: If case profile NOT found, return NULL response
            if (caseEntity == null) {
                return new ApiBaseResponse<>(
                        HttpStatus.valueOf(404),
                        SystemMsgCode.E01010,
                        "案件未找到",
                        null);
            }

            // [STEP]: Convert CaseEntity to CaseResponse.
            CaseResponse caseResponse = CaseResponse.builder()
                    .id(caseEntity.getId())
                    .familyIncome(caseEntity.getFamilyIncome())
                    .incomeSource(caseEntity.getIncomeSource())
                    .cohabitants(caseEntity.getCohabitants())
                    .healthStatus(caseEntity.getHealthStatus())
                    .situationDescription(caseEntity.getSituationDescription())
                    .needs(caseEntity.getNeeds())
                    .treatment(caseEntity.getTreatment())
                    .build();

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    caseResponse);

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(500),
                    SystemMsgCode.E01010,
                    "查詢失敗",
                    null);
        }
    }


    /**
     * [METHOD]: updateCaseBackground() update case background by case ID
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseResponse> updateCaseBackground(CaseRequest reqBody) {

        try {
            // [STEP]: Retrieves data from request and build CaseEntity.
            CaseEntity readyToUpdateCaseEntity = CaseEntity.builder()
                    .id(Long.valueOf(reqBody.getCaseId()))
                    .familyIncome(reqBody.getFamilyIncome())
                    .incomeSource(reqBody.getIncomeSource())
                    .cohabitants(reqBody.getCohabitants())
                    .healthStatus(reqBody.getHealthStatus())
                    .situationDescription(reqBody.getSituationDescription())
                    .needs(reqBody.getNeeds())
                    .treatment(reqBody.getTreatment())
                    .build();


            // [STEP]: Update case profile into the database.
            caseDao.updateCaseBackground(readyToUpdateCaseEntity);

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "更新成功",
                    null);
        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.E01010,
                    "更新失敗",
                    null);
        }
    }

    /**
     * [METHOD]: createCaseHistory() creates a new case profile
     *
     * @param reqBody CaseRequest containing case profile details.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<CaseHistoryResponse> createCaseHistory(CaseHistoryRequest reqBody) {
        try {
            // [STEP]: Create CaseEntity using the provided input data
            CaseHistoryEntity readyToInsertCaseHistoryEntity = CaseHistoryEntity.builder()
                    .id(Long.valueOf(reqBody.getCaseId()))
                    .caseId(Long.valueOf(reqBody.getCaseId()))
                    .sponsorId(Long.valueOf(reqBody.getSponsorId()))
                    .applyTime(reqBody.getApplyTime())
                    .result(reqBody.getResult())
                    .build();


            // [STEP]: Insert case profile into the database
            caseDao.createCaseHistory(readyToInsertCaseHistoryEntity);

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.S01010,
                    "新增成功",
                    null);

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.E01010,
                    "新增失敗",
                    null);
        }
    }


    /**
     * [METHOD]: getCaseBackground() retrieves case profile by case ID
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<List<CaseHistoryResponse>> getCaseHistory(CaseHistoryRequest reqBody) {
        try {
            // [STEP]: Convert the caseId from the request body into a Long
            Long id = Long.valueOf(reqBody.getCaseId());

            // [STEP]: Fetch data from the database by caseId
            List<CaseHistoryEntity> caseHistoryEntities = caseDao.getCaseHistoryByCaseId(id);

            // [CASE]: If case profile NOT found, return NULL response
            if (caseHistoryEntities == null) {
                return new ApiBaseResponse<>(
                        HttpStatus.valueOf(200),
                        SystemMsgCode.E01010,
                        "案件未找到",
                        null);
            }

            // [STEP]: Convert CaseEntity to CaseResponse.
            List<CaseHistoryResponse> caseHistoryList = caseHistoryEntities.stream()
                    .map(entity -> CaseHistoryResponse.builder()
                        .id(entity.getId())
                        .caseId(entity.getCaseId())
                        .sponsorName(entity.getSponsorName())
                        .sponsorType(entity.getSponsorType())
                        .applyTime(entity.getApplyTime())
                        .result(entity.getResult())
                        .build()
                    )
                    .collect(Collectors.toList());

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    caseHistoryList);

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(500),
                    SystemMsgCode.E01010,
                    "查詢失敗",
                    null);
        }
    }


    /**
     * [METHOD]: deleteCaseHistory() delete case history by history IDs. Multiple deletion using EXPIRE
     *
     * @param reqBody CaseHistoryRequest containing list of the history IDs.
     * @return ApiBaseResponse
     * */
    // Current uses multiple deletion. And whether true deletion or EXPIRE.
    public ApiBaseResponse<CaseHistoryResponse> deleteCaseHistories(CaseHistoryRequest reqBody) {
        try {
            // DEBUG
            System.out.println(reqBody.getHistoryIds());

            // [STEP]: Update the status to "EXPIRE" for the given sponsorIds in the database.
            caseDao.deleteCaseHistories(reqBody.getHistoryIds());

            // [CASE]: Success response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "刪除補助申請表成功",
                    null
            );
        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.E01010,
                    "刪除補助申請表失敗",
                    null
            );
        }
    }



    /**
     * [METHOD]: downloadApplications() handles the generation and download of prefilled application documents
     *
     * @param reqBody CaseRequest containing the case ID and sponsor ID.
     * @return ResponseEntity<byte[]> containing the application document in a byte array.
     *          The response includes:
     *         - HTTP status 200 (OK) and the generated document as an attachment if the process is successful.
     *         - HTTP status 404 (NOT FOUND) if either the case profile or sponsor details cannot be found.
     *         - HTTP status 500 (INTERNAL SERVER ERROR) if any error occurs during the document generation or retrieval.
     */
    public ResponseEntity<byte[]> downloadCaseApplications(CaseRequest reqBody) {
        try {
            // [STEP]: Get caseId from request.
            Long caseId = Long.valueOf(reqBody.getCaseId());
            // [STEP]: Get caseId from request.
            Long sponsorId = Long.valueOf(reqBody.getSponsorId());

            // [STEP]: Fetch case profile from the database by caseId.
            CaseEntity caseEntity = caseDao.getCaseProfileById(caseId);
            // [STEP]: Fetch case application form from the database by sponsorId.
            SponsorEntity sponsorEntity = sponsorDao.getSponsorDetailById(sponsorId);

            // [CASE]: If case profile or sponsor application NOT found, return NULL response.
            if (caseEntity == null || sponsorEntity == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // [STEP]: Define application template path
            String templatePath = templatePaths.basePath(sponsorId);
            System.out.println("Template Path: " + templatePath);

            // [STEP]: Load the application template
            XWPFDocument document = DocumentUtils.loadTemplate(templatePath);

            // [TEMP]: Debug document content
//            printDocumentContent(document);

            // [STEP]: Fill the application template with the specific case profile
            document = DocumentUtils.updateTemplate(document, caseEntity);

            // [STEP]: Convert document to byte array
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            document.write(bos);
            byte[] documentBytes = bos.toByteArray();
            bos.close();

            // [STEP]: Sanitize file name to avoid operating system restrictions
            String safeFileName = sponsorEntity.getName().replaceAll("[^a-zA-Z0-9.-]", "_");

            // [STEP]: Set up HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + safeFileName + ".docx");

            // [CASE]: Success response
            return new ResponseEntity<>(documentBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error response
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    // [TEMP]: For document debug
    private static void printDocumentContent(XWPFDocument document) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            System.out.println("Paragraph: " + paragraph.getText());
        }
        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        System.out.println("Table Cell Paragraph: " + paragraph.getText());
                    }
                }
            }
        }
    }

}
