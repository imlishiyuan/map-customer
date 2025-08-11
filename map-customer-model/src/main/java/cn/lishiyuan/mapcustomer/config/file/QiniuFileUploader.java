package cn.lishiyuan.mapcustomer.config.file;

import cn.lishiyuan.mapcustomer.utils.QiniuUitls;
import com.qiniu.util.StringMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Slf4j
@Component
public class QiniuFileUploader implements FileUploader {
    public static final String PLATFORM ="qiniu";


    @Override
    public GenerateKey generateByFileExtend(String bucketName,String extend) {
        String fileName = UUID.randomUUID().toString();
        // 一天后删除，在保存之后需要持久化
        // 超时时间 3600s
        String key = fileName + "." + extend;
        StringMap policy = new StringMap();
        policy.put("insertOnly",0);
        String uploadToken = QiniuUitls.AUTH.uploadToken(bucketName, key,3600,policy);
        GenerateKey generateKey = new GenerateKey();
        generateKey.setKey(key);
        generateKey.setToken(uploadToken);
        generateKey.setPlatform(PLATFORM);
        return generateKey;
    }


    @Override
    public GenerateKey generateByFileName(String bucketName,String fileName) {
        // 一天后删除，在保存之后需要持久化
        // 超时时间 3600s
        StringMap policy = new StringMap();
        policy.put("insertOnly",0);
        String uploadToken = QiniuUitls.AUTH.uploadToken(bucketName, fileName,3600,policy);
        GenerateKey generateKey = new GenerateKey();
        generateKey.setKey(fileName);
        generateKey.setToken(uploadToken);
        generateKey.setPlatform(PLATFORM);
        return generateKey;
    }

}
