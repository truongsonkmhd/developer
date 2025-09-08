package vn.gov.moit.service;

import org.springframework.stereotype.Service;

@Service
public class RetryPolicyService {

    public boolean shouldRetry(Exception e, int retryCount, int maxRetries) {
        // Logic xác định có nên retry hay không
        return isRetryableException(e) && retryCount < maxRetries;
    }

    private boolean isRetryableException(Exception e) {
        return true;
    }

}
