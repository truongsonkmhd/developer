package vn.gov.moit.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.gov.moit.constant.DvcErrorConstants;
import vn.gov.moit.evenlop.common.response.Result;

/**
 * Strategy pattern để xử lý các loại lỗi khác nhau từ DVC
 */
@Component
@Slf4j
public class DvcErrorHandlingStrategy {

    public enum RetryDecision {
        SUCCESS,              // Thành công, không cần retry
        RETRY_IMMEDIATELY,    // Retry ngay lập tức
        RETRY_WITH_DELAY,     // Retry với delay
        NO_RETRY_DLQ,         // Không retry, gửi vào DLQ
        NO_RETRY_SUCCESS      // Không retry nhưng coi như thành công (edge case)
    }

    public RetryDecision analyzeError(Result dvcResult, int currentRetryCount, int maxRetries) {
        if (dvcResult == null || dvcResult.getCode() == null) {
            log.error("KẾT QUẢ HOẶC MÃ LỖI NULL - xử lý như lỗi hệ thống");
            return currentRetryCount < maxRetries ? RetryDecision.RETRY_WITH_DELAY : RetryDecision.NO_RETRY_DLQ;
        }

        String errorCode = dvcResult.getCode();

        // Trường hợp thành công
        if (DvcErrorConstants.isSuccess(errorCode)) {
            return RetryDecision.SUCCESS;
        }

        // Lỗi có thể thử lại (sự cố hệ thống tạm thời)
        if (DvcErrorConstants.isRetryableError(errorCode)) {
            if (currentRetryCount < maxRetries) {
                log.info("LỖI CÓ THỂ THỬ LẠI - Mã lỗi: {}, Số lần thử: {}/{}",
                    errorCode, currentRetryCount, maxRetries);
                return RetryDecision.RETRY_WITH_DELAY;
            } else {
                log.warn("ĐẠT SỐ LẦN THỬ LẠI TỐI ĐA - Mã lỗi: {}", errorCode);
                return RetryDecision.NO_RETRY_DLQ;
            }
        }

        // Lỗi cấu hình/dữ liệu - cần can thiệp thủ công
        if (DvcErrorConstants.requiresUserAction(errorCode)) {
            log.error("LỖI CẦN CAN THIỆP THỦ CÔNG - Mã lỗi: {}, không cần thử lại", errorCode);
            return RetryDecision.NO_RETRY_DLQ;
        }

        // Xử lý các mã lỗi cụ thể
        switch (errorCode) {
            case DvcErrorConstants.DVC_ERROR_DUPLICATE_MESSAGE:
                log.warn("PHÁT HIỆN MESSAGE TRÙNG LẶP - Mã lỗi: {}, xử lý như thành công", errorCode);
                return RetryDecision.NO_RETRY_SUCCESS;

            case DvcErrorConstants.INTERNAL_ERROR_SYSTEM_ERROR:
            case DvcErrorConstants.INTERNAL_ERROR_INVALID_RESPONSE:
                if (currentRetryCount < maxRetries) {
                    log.info("LỖI HỆ THỐNG NỘI BỘ - Mã lỗi: {}, Số lần thử: {}/{}",
                        errorCode, currentRetryCount, maxRetries);
                    return RetryDecision.RETRY_WITH_DELAY;
                } else {
                    return RetryDecision.NO_RETRY_DLQ;
                }

            default:
                // Lỗi không xác định - thử lại thận trọng
                log.warn("LỖI KHÔNG XÁC ĐỊNH - Mã lỗi: {}, thử lại thận trọng", errorCode);
                if (currentRetryCount < maxRetries / 2) { // Thử lại ít hơn cho lỗi không xác định
                    return RetryDecision.RETRY_WITH_DELAY;
                } else {
                    return RetryDecision.NO_RETRY_DLQ;
                }
        }
    }

    public long calculateRetryDelay(int retryCount, long baseDelay) {
        // Exponential backoff với jitter
        long delay = baseDelay * (long) Math.pow(2, retryCount);

        // Thêm jitter (±20%)
        double jitter = 0.8 + (Math.random() * 0.4); // 0.8 to 1.2
        delay = (long) (delay * jitter);

        // Giới hạn thời gian chờ tối đa 5 phút
        return Math.min(delay, 300000L);
    }

    public String getErrorAnalysis(Result dvcResult) {
        if (dvcResult == null || dvcResult.getCode() == null) {
            return "Không có phản hồi từ DVC hoặc phản hồi không hợp lệ";
        }

        String errorCode = dvcResult.getCode();
        String errorMessage = dvcResult.getDescription();

        if (DvcErrorConstants.isSuccess(errorCode)) {
            return "Đồng bộ thành công";
        }

        StringBuilder analysis = new StringBuilder();
        analysis.append("Mã lỗi: ").append(errorCode).append(" - ");
        analysis.append(DvcErrorConstants.getErrorMessage(errorCode));

        if (errorMessage != null && !errorMessage.trim().isEmpty() &&
            !errorMessage.equals(DvcErrorConstants.getErrorMessage(errorCode))) {
            analysis.append(" | Chi tiết: ").append(errorMessage);
        }

        // Thêm khuyến nghị
        if (DvcErrorConstants.requiresUserAction(errorCode)) {
            analysis.append(" | Cần can thiệp thủ công để sửa cấu hình/dữ liệu");
        } else if (DvcErrorConstants.isRetryableError(errorCode)) {
            analysis.append(" | Có thể thử lại sau");
        }

        return analysis.toString();
    }
}
