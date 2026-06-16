package com.ds.service;

import com.ds.controller.vo.request.SponsorRequest;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.SponsorResponse;
import com.ds.dao.SponsorDao;
import com.ds.dao.entity.SponsorEntity;
import com.ds.enums.SystemMsgCode;
import com.ds.utils.DocumentUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SponsorService {

    @Autowired
    private SponsorDao sponsorDao;

    @Autowired
    private com.ds.utils.TemplatePaths templatePaths;

    /**
     * [METHOD]: querySponsorProjects() retrieves ACTIVE sponsor projects from the database
     *
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<List<SponsorResponse>> querySponsorProjects() {
        try {
            // [STEP]: Create SponsorEntity using the provided input data
            List<SponsorEntity> sponsorEntities = sponsorDao.getActiveSponsors();

            // [STEP]: Convert SponsorEntity to SponsorResponse
            List<SponsorResponse> sponsorList = sponsorEntities.stream()
                    .map(entity -> SponsorResponse.builder()
                            .id(entity.getId())
                            .name(entity.getName())
                            .organization(entity.getOrganization())
                            .type(entity.getType())
                            .url(entity.getUrl())
                            .memo(entity.getMemo())
                            .filepath(entity.getFilepath())
                            .build()
                    )
                    .collect(Collectors.toList());
            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    sponsorList);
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
     * [METHOD]: createSponsorProject() creates a new sponsor project
     *
     * @param file The file associated with the sponsor project, typically an application or project document.
     * @param name The name of the sponsor.
     * @param organization The organization to which the sponsor belongs.
     * @param type The type of sponsor (e.g., corporate, individual).
     * @param url The URL related to the sponsor's project or organization.
     * @param memo The memo related to the sponsor application version.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<SponsorResponse> createSponsorProject(MultipartFile file, String name, String organization, String type, String url, String memo) {
        try {
            // [CASE]: If file is NOT provided or is empty, return NULL response
            if (file == null || file.isEmpty()) {
                System.out.println("File is not received or it's empty.");
                return new ApiBaseResponse<>(
                        HttpStatus.valueOf(404),
                        SystemMsgCode.E01010,
                        "申請表原檔案未找到或空白",
                        null);
            } else {
                System.out.println("File received: " + file.getOriginalFilename());
            }

            // [STEP]: Create SponsorEntity using the provided input data
            SponsorEntity readyToInsertSponsorEntity = SponsorEntity.builder()
                    .name(name)
                    .organization(organization)
                    .type(type)
                    .url(url)
                    .memo(memo)
                    .build();

            // [STEP]: Insert sponsor detail into the database.
            SponsorEntity sponsorEntity = sponsorDao.createSponsorDetail(readyToInsertSponsorEntity);

            // [STEP]: Get MIME type of the uploaded file
            String mimeType = file.getContentType();
            System.out.println("Uploaded file MIME type: " + mimeType);

            // [STEP]: Rename the uploaded file based on the MIME type and sponsor ID
            String fileName;
            Long sponsorId = sponsorEntity.getId();

            // TODO: Front-end only allows upload of .docx extension type.
            // [CASE]: For .doc files
            if ("application/msword".equals(mimeType)) {
                fileName = sponsorEntity.getId() + ".doc";
            // [CASE]: For .docx files
            } else if ("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(mimeType)) {
                fileName = sponsorEntity.getId() + ".docx";
            // [CASE]: For other MIME types save with a generic extension
            } else {
                fileName = sponsorEntity.getId() + ".unknown";
            }

            // [STEP]: Resolve the configured templates directory and target path.
            Path path = templatePaths.resolve(fileName);
            // [STEP]: Copy the uploaded file, overwriting any existing version.
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            // [STEP]: After saving the file, update the sponsor entity with the file path
            String filepath = path.toString();  // Or use a relative path if preferred
            sponsorEntity.setFilepath(filepath);

            // [STEP]: Update the sponsor in the database with the file path
            sponsorDao.updateSponsorFilePath(sponsorEntity);

            // [STEP]: Create the SponsorResponse containing the sponsorId
            SponsorResponse sponsorResponse = SponsorResponse.builder()
                    .id(sponsorEntity.getId())
                    .build();

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.S01010,
                    "新增成功",
                    sponsorResponse);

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
     * [METHOD]: getSponsorDetail() retrieves sponsor project details by sponsor ID
     *
     * @param reqBody SponsorRequest containing the sponsor ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<SponsorResponse> getSponsorDetail(SponsorRequest reqBody) {
        try {
            // [STEP]: Convert the sponsorId from the request body into a Long
            Long sponsorId = Long.valueOf(reqBody.getSponsorId());

            // [STEP]: Fetch sponsor details from the database using the sponsorId
            SponsorEntity sponsorEntity = sponsorDao.getSponsorDetailById(sponsorId);

            // [CASE]: If sponsor project NOT found, return NULL return response
            if (sponsorEntity == null) {
                return new ApiBaseResponse<>(
                        HttpStatus.valueOf(404),
                        SystemMsgCode.E01010,
                        "補助案件未找到",
                        null);
            }

            // [STEP]: Construct the file URL based on sponsorId (assuming file is stored at a known path)
            String filepath = "/static/templates/" + sponsorEntity.getId() + ".docx";

            // [STEP]: Convert SponsorEntity to SponsorResponse
            SponsorResponse sponsorResponse = SponsorResponse.builder()
                    .id(sponsorEntity.getId())
                    .name(sponsorEntity.getName())
                    .organization(sponsorEntity.getOrganization())
                    .type(sponsorEntity.getType())
                    .url(sponsorEntity.getUrl())
                    .memo(sponsorEntity.getMemo())
                    .filepath(filepath)
                    .build();

            // [CASE]: Success response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    sponsorResponse);

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(500),
                    SystemMsgCode.E01010,
                    "查詢失敗",
                    null);
        }
    }


    /**
     * [METHOD]: updateSponsorProject() update sponsor project detail by sponsor ID
     *
     * @param reqBody SponsorRequest containing the sponsor ID.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<SponsorResponse> updateSponsorProject(SponsorRequest reqBody) {
        try {
            // [STEP]: Create SponsorEntity using the provided input data
            SponsorEntity readyToUpdateSponsorEntity = SponsorEntity.builder()
                    .id(reqBody.getSponsorId())
                    .name(reqBody.getName())
                    .organization(reqBody.getOrganization())
                    .type(reqBody.getType())
                    .url(reqBody.getUrl())
                    .memo(reqBody.getMemo())
                    .build();

            // [STEP]: Update sponsor details in the database
            sponsorDao.updateSponsorDetail(readyToUpdateSponsorEntity);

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
     * [METHOD]: updateSponsorProjectFile() update sponsor project fail by sponsor ID
     *
     * @param file The file associated with the sponsor project, typically an application or project document.
     * @param id The ID of the sponsor project.
     * @return ApiBaseResponse
     * */
    public ApiBaseResponse<SponsorResponse> updateSponsorProjectFile(MultipartFile file, String id) {
        try {
            // [CASE]: If file is NOT provided or is empty, return NULL response
            if (file == null || file.isEmpty()) {
                System.out.println("File is not received or it's empty.");
                return new ApiBaseResponse<>(
                        HttpStatus.valueOf(404),
                        SystemMsgCode.E01010,
                        "申請表原檔案未找到或空白",
                        null);
            } else {
                System.out.println("File received: " + file.getOriginalFilename());
            }

            // [STEP]: Convert the sponsorId from the request body into a Long
            Long sponsorId = Long.valueOf(id);


            // [STEP]: Get MIME type of the uploaded file
            String mimeType = file.getContentType();
            System.out.println("Uploaded file MIME type: " + mimeType);

            // [STEP]: Rename the uploaded file based on the MIME type and sponsor ID
            String fileName;

            // TODO: Front-end only allows upload of .docx extension type.
            // [CASE]: For .doc files
            if ("application/msword".equals(mimeType)) {
                fileName = sponsorId + ".doc";
                // [CASE]: For .docx files
            } else if ("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(mimeType)) {
                fileName = sponsorId + ".docx";
                // [CASE]: For other MIME types save with a generic extension
            } else {
                fileName = sponsorId + ".unknown";
            }

            // [STEP]: Resolve the configured templates directory and target path.
            Path path = templatePaths.resolve(fileName);
            // [STEP]: Copy the uploaded file, overwriting any existing version.
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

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
                    "新增失敗",
                    null);
        }
    }

    /**
     * [METHOD]: deleteSponsorProjects() delete sponsor projects by sponsor IDs
     *
     * @param reqBody SponsorRequest containing list of the sponsor IDs.
     * @return ApiBaseResponse
     * */
    // TODO: Decide single or multiple deletion. Current uses multiple deletion. And whether true deletion or EXPIRE.
    public ApiBaseResponse<SponsorResponse> deleteSponsorProjects(SponsorRequest reqBody) {
        try {
            // DEBUG
            System.out.println(reqBody.getSponsorIds());

            // [STEP]: Update the status to "EXPIRE" for the given sponsorIds in the database.
            sponsorDao.deleteSponsorProjects(reqBody.getSponsorIds());

            // [STEP]: Loop through each sponsorId to delete the corresponding file
            for (Long sponsorId : reqBody.getSponsorIds()) {
                // TODO: Currently only handles .docx extension type.
                // [STEP]: Construct full file path based on current sponsor ID and extension
                Path filepath = templatePaths.resolve(sponsorId + ".docx");

                // [CASE]: If file exist, delete file
                if (Files.exists(filepath)) {
                    try {
                        // [STEP]: Delete file
                        Files.delete(filepath);
                        // DEBUG
                        System.out.println("File deleted: " + filepath.toString());
                    } catch (IOException e) {
                        // DEBUG
                        System.out.println("Failed to delete file: " + filepath.toString());
                    }
                } else {
                    // [CASE]: If the file doesn't exist, log the issue
                    System.out.println("No file found for sponsorId: " + sponsorId);
                }
            }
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
     * [METHOD]: getSponsorSuccess() retrieves sponsor success details by case ID
     *
     * @param reqBody SponsorRequest containing the case ID.
     * @return ApiBaseResponse
     * */

    public ApiBaseResponse<List<SponsorResponse>> querySponsorSuccessRate(SponsorRequest reqBody) {
        try {
            // [STEP]: Convert the sponsorId from the request body into a Long
            Long caseId = Long.valueOf(reqBody.getCaseId());
            // [STEP]: Fetch active sponsors with their success rate
            List<SponsorEntity> sponsorEntities = sponsorDao.querySponsorSuccessRate(caseId);

            // [STEP]: Convert SponsorEntity to SponsorResponse
            List<SponsorResponse> sponsorList = sponsorEntities.stream()
                    .map(entity -> {
                        // Build filepath dynamically for each sponsor
                        String filepath = "/static/templates/" + entity.getId() + ".docx";

                        return SponsorResponse.builder()
                                .id(entity.getId())
                                .name(entity.getName())
                                .organization(entity.getOrganization())
                                .type(entity.getType())
                                .url(entity.getUrl())
                                .memo(entity.getMemo())
                                .filepath(filepath)
                                .successRate(entity.getSuccessRate() != null
                                        ? entity.getSuccessRate() + "%"
                                        : "尚無資料")
                                .build();
                    })
                    .collect(Collectors.toList());

            // [CASE]: Success Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(200),
                    SystemMsgCode.SUCCESS,
                    "查詢成功",
                    sponsorList
            );

        } catch (Exception e) {
            e.printStackTrace();
            // [CASE]: Error Response
            return new ApiBaseResponse<>(
                    HttpStatus.valueOf(500),
                    SystemMsgCode.E01010,
                    "查詢失敗",
                    null
            );
        }
    }


    /**
     * [METHOD]: downloadOriginalApplication() handles the generation and download of prefilled application documents
     *
     * @param reqBody SponsorRequest containing the case ID and sponsor ID.
     * @return ResponseEntity<byte[]> containing the application document in a byte array.
     *          The response includes:
     *         - HTTP status 200 (OK) and the generated document as an attachment if the process is successful.
     *         - HTTP status 404 (NOT FOUND) if either the case profile or sponsor details cannot be found.
     *         - HTTP status 500 (INTERNAL SERVER ERROR) if any error occurs during the document generation or retrieval.
     */
    public ResponseEntity<byte[]> downloadOriginalApplication(SponsorRequest reqBody) {
        try {
            // [STEP]: Get caseId from request.
            Long sponsorId = Long.valueOf(reqBody.getSponsorId());

            // [STEP]: Fetch case application form from the database by sponsorId.
            SponsorEntity sponsorEntity = sponsorDao.getSponsorDetailById(sponsorId);

            // [CASE]: If case profile or sponsor application NOT found, return NULL response.
            if (sponsorEntity == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // [STEP]: Define application template path
            String templatePath = templatePaths.basePath(sponsorId);
            System.out.println("Template Path: " + templatePath);

            // [STEP]: Load the application template
            XWPFDocument document = DocumentUtils.loadTemplate(templatePath);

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


    /**
     * [METHOD]: calculateSuccessRate() calculates the success rate of each sponsor project for the case
     *
     * @param reqBody CaseRequest containing the case ID.
     * @return rate list
     * */


}
