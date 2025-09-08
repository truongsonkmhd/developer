package vn.gov.moit.util;

import io.minio.*;
import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.FileSystems;
import java.util.Base64;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Component
public class MinioUtil {

    MinioClient minioClient;

    @NonFinal
    @Value("${minio.bucket-name:attp}")
    String minioBucketName;

    @NonFinal
    @Value("${temp-folder-path:.\\temp\\}")
    private String FOLDER_TEMP;

    private static final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    @PostConstruct
    public void initBucket() {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioBucketName).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioBucketName).build());
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    public boolean uploadFile(UUID id, String fileName, String base64String) {
        String fileTempPath = FOLDER_TEMP + id.toString() + "." + FileNameUtils.getExtension(fileName);
        File fileTemp = new File(fileTempPath);
        try {
            if (!fileTemp.exists()) {
                fileTemp.createNewFile();
            }
            byte[] decodedBytes = Base64.getDecoder().decode(base64String);
            try (FileOutputStream fos = new FileOutputStream(fileTemp.getAbsolutePath())) {
                fos.write(decodedBytes);
            }
            minioClient.uploadObject(
                UploadObjectArgs.builder().bucket(minioBucketName).object(UUID.randomUUID().toString()).filename(fileTempPath).build()
            );
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return false;
        } finally {
            try {
                fileTemp.delete();
            } catch (Exception ignore) {}
        }
        return true;
    }

    public byte[] getBytesFile(UUID id) {
        try {
            GetObjectResponse object = minioClient.getObject(GetObjectArgs.builder().bucket(minioBucketName).object(id.toString()).build());
            return object.readAllBytes();
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    public boolean deleteFile(UUID id) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(minioBucketName).object(id.toString()).build());
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return false;
        }
        return true;
    }
}
