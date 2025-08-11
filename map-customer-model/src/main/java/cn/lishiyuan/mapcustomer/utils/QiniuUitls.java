package cn.lishiyuan.mapcustomer.utils;

import cn.lishiyuan.mapcustomer.exception.BizException;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.qiniu.util.UrlSafeBase64;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
public class QiniuUitls {
    private final static String ACCESS_KEY="key";

    private final static String ACCESS_SECRET="secret";

    private static final DateTimeFormatter UTC_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");


    public static final  String DEFAULT_BUCKET = "ajdsghajkhdbkjahb";

    public static final String BASE_URL = "//file.liganma.com/";

    public static final Auth AUTH = Auth.create( ACCESS_KEY, ACCESS_SECRET);

    private static final Configuration CFG = new Configuration();
    private static final UploadManager UPLOAD_MANAGER = new UploadManager(CFG);


    public static String encodedEntryURI(String bucketName,String key){
        return UrlSafeBase64.encodeToString(bucketName.concat(":").concat(key));
    }
    // yyyyMMddTHHmmssZ
    public static String nowUTCTime(){
        return LocalDateTime.now(ZoneId.of("UTC")).format(UTC_DATE_TIME_FORMATTER);
    }

    public static String upload(byte[] bytes,String fileName){
        try {
            String upToken = AUTH.uploadToken(DEFAULT_BUCKET);
            // 调用上传方法
            Response res = UPLOAD_MANAGER.put(bytes , fileName, upToken);
            log.info("upload file: {}, response: {}",fileName,res.bodyString());
            return BASE_URL.concat(fileName);
        }catch (QiniuException e){
            throw new BizException("上传文件失败",e);
        }
    }

    public static String upload(File file,String fileName){
        try {
            // 上传poi文件夹
            String upToken = AUTH.uploadToken(DEFAULT_BUCKET);
            // 调用上传方法
            Response res = UPLOAD_MANAGER.put(file , fileName, upToken);
            log.info("upload file: {}, response: {}",fileName,res.bodyString());
            return BASE_URL.concat(fileName);
        }catch (QiniuException e){
            throw new BizException("上传文件失败",e);
        }
    }
}