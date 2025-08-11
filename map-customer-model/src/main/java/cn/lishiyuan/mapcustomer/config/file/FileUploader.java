package cn.lishiyuan.mapcustomer.config.file;

import lombok.Data;

public interface FileUploader {

    public static final long EXPRIED_SECONDS = 24 * 60 * 60;

    GenerateKey generateByFileExtend(String bucketName,String extend);

    GenerateKey generateByFileName(String bucketName,String fileName);



    @Data
    public static class GenerateKey{
        private String platform;
        private String key;
        private String token;
    }

}
