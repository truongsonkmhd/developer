package vn.gov.moit.util.fileServer;

import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.DocumentAttachment;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

@Component
@RequiredArgsConstructor
@Slf4j
public class FileServerUtil {

    private final CallApiUtil callApiUtil;

    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    public static final String GET_FILE_API = "/files/get";
    public static final String POST_COMBINED_FILE_API = "/files/pdf/combined/base64";
    public static final String POST_DOWLOAD_COMBINED_FILE_WORD_BCA_API = "/files/find-word-bca";
    public static final String POST_DOWLOAD_COMBINED_FILE_WORD_API = "/files/word/combined/zip";
    public static final String POST_DOWLOAD_COMBINED_FILE_PDF_API = "/files/pdf/combined/zip";
    public static final String UPDATE_FILE_API = "/files/update-file";
    public static final String UPLOAD_FILE = "/files/upload";
    public static final String BASE64_FILE_API = "/files/base64-file";
    public static final String DELETE_FILE_API = "/files";
    @Transactional
    public FileDataResponse uploadFile(FileDataDTO fileDataDTO) {
        String url = BASE_URL_FILE_SERVICE + UPLOAD_FILE;
        return this.callApiUtil.createRestTemplate(url, fileDataDTO, HttpMethod.POST, null, FileDataResponse.class);
    }

    @Transactional
    public FileDataResponse updateFile(UUID id, FileDataDTO fileDataDTO) {
        String url = BASE_URL_FILE_SERVICE + UPDATE_FILE_API;
        Map<String, Object> params = new HashMap<>();
        params.put("fileId", id.toString());
        return this.callApiUtil.createRestTemplate(url, fileDataDTO, HttpMethod.PUT, params, FileDataResponse.class);
    }

    public String base64File(UUID id) {
        String url = BASE_URL_FILE_SERVICE + BASE64_FILE_API;
        Map<String, Object> params = new HashMap<>();
        params.put("fileId", id.toString());
        return this.callApiUtil.createRestTemplateDownloadFile(url, null, HttpMethod.GET, params, String.class);
    }

    public ByteArrayResource ByteArrayResourceById(UUID id) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        return this.callApiUtil.createRestTemplateDownloadFile(
                BASE_URL_FILE_SERVICE + GET_FILE_API,
                null,
                HttpMethod.GET,
                params,
                ByteArrayResource.class
            );
    }

    public boolean deleteFile(UUID id){
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        return this.callApiUtil.createRestTemplateDownloadFile(
            BASE_URL_FILE_SERVICE + DELETE_FILE_API,
            null,
            HttpMethod.DELETE,
            params,
            Boolean.class
        );
    }
}
