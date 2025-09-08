package vn.gov.moit.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;

@Component
@Slf4j
public class FileUtils {

    private final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    public Boolean writeToFile(String path, String fileName, String content) {
        try {
            File folder = new File(path);
            File file = new File(path + PATH_SEPARATOR + fileName);
            if(!folder.exists()) folder.mkdirs();
            if(file.createNewFile()) {
                FileWriter fileWrite = new FileWriter(file, StandardCharsets.UTF_8);
                fileWrite.write(content);
                fileWrite.close();
            }else{
                FileWriter fileWrite = new FileWriter(file, StandardCharsets.UTF_8);
                fileWrite.write(content);
                fileWrite.close();
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return false;
        }
        return true;
    }
}
