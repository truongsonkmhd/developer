package vn.gov.moit.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class LogUtil {

    public static void info(String message, Throwable ex){
        CompletableFuture.runAsync(() -> {
            log.info(message, ex);
        });

        if(log.isInfoEnabled()) {
            CompletableFuture.runAsync(() -> {
                // todo call API ghi log vào mongo DB
                try {

                } catch (Exception e){
                    log.error(e.getMessage(), e);
                }
            });
        }
    }

    public static void info(String message){
        CompletableFuture.runAsync(() -> {
            log.info(message);
        });

        if(log.isInfoEnabled()) {
            CompletableFuture.runAsync(() -> {
                // todo call API ghi log vào mongo DB
                try {

                } catch (Exception e){
                    log.error(e.getMessage(), e);
                }
            });
        }
    }

    public static void debug(String message, Throwable ex){
        CompletableFuture.runAsync(() -> {
            log.debug(message, ex);
        });

        if(log.isDebugEnabled()) {
            CompletableFuture.runAsync(() -> {
                // todo call API ghi log vào mongo DB
                try {

                } catch (Exception e){
                    log.error(e.getMessage(), e);
                }
            });
        }
    }

    public static void debug(String message){
        CompletableFuture.runAsync(() -> {
            log.debug(message);
        });

        if(log.isDebugEnabled()) {
            CompletableFuture.runAsync(() -> {
                // todo call API ghi log vào mongo DB
                try {

                } catch (Exception e){
                    log.error(e.getMessage(), e);
                }
            });
        }
    }

    public static void error(String message, Throwable ex){
        CompletableFuture.runAsync(() -> {
            log.error(message, ex);
        });

        if(log.isErrorEnabled()) {
            CompletableFuture.runAsync(() -> {
                // todo call API ghi log vào mongo DB
                try {

                } catch (Exception e){
                    log.error(e.getMessage(), e);
                }
            });
        }
    }

    public static void error(String message){
        CompletableFuture.runAsync(() -> {
            log.error(message);
        });

        if(log.isErrorEnabled()) {
            CompletableFuture.runAsync(() -> {
                // todo call API ghi log vào mongo DB
                try {

                } catch (Exception e){
                    log.error(e.getMessage(), e);
                }
            });
        }
    }
}
