package cn.lishiyuan.mapcustomer.controller;



import cn.lishiyuan.mapcustomer.config.context.AccountContext;
import cn.lishiyuan.mapcustomer.exception.BizException;
import cn.lishiyuan.mapcustomer.service.ImportService;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("amap")
public class AmapController {

    @Resource
    private ImportService importService;

    @PostMapping("importCat")
    public void importPoi(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BizException("请选择上传文件");
        }

        AccountContext me = AccountContext.me();
        if(Objects.isNull(me)){
            throw new BizException("无权限");
        }

        if(Objects.isNull(me.getAccount())){
            throw new BizException("无权限");
        }

        if(!me.getAccount().isAdmin()){
            throw new BizException("无权限");
        }

        File tempFile = File.createTempFile(IdGenerator.uuid(), null);
        file.transferTo(tempFile);
        importService.importAmapPoi(tempFile);
    }

    @PostMapping("importAddress")
    public void importAddress(@RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new BizException("请选择上传文件");
        }

        AccountContext me = AccountContext.me();
        if(Objects.isNull(me)){
            throw new BizException("无权限");
        }

        if(Objects.isNull(me.getAccount())){
            throw new BizException("无权限");
        }

        if(!me.getAccount().isAdmin()){
            throw new BizException("无权限");
        }

        File tempFile = File.createTempFile(IdGenerator.uuid(), null);
        file.transferTo(tempFile);
        importService.importAmapAddress(tempFile);
    }

    @GetMapping("address")
    public List<ImportService.AddressCode> getAddress() {
        return importService.allAddress();
    }

    @GetMapping("cat")
    public List<ImportService.PoiNode> getPoi() {
        return importService.allTypes();
    }
}
