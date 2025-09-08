package vn.gov.moit.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class HttpHeaderUtil {

    public static String encodeFilenameDownload(String filename) {
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8)
            .replaceAll("\\+", "%20");
        return "attachment; filename*=UTF-8''" + encodedFilename;
    }

    public static String encodeFilenamePreview(String filename) {
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8)
            .replaceAll("\\+", "%20");
        return "inline; filename*=UTF-8''" + encodedFilename;
    }
}
