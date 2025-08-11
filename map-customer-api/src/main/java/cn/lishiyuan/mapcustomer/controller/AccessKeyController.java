package cn.lishiyuan.mapcustomer.controller;


import cn.lishiyuan.mapcustomer.config.context.AccountContext;
import cn.lishiyuan.mapcustomer.domain.SimplePage;
import cn.lishiyuan.mapcustomer.domain.req.AddSiteConfig;
import cn.lishiyuan.mapcustomer.domain.req.ListAkCondition;
import cn.lishiyuan.mapcustomer.domain.req.LoginInfo;
import cn.lishiyuan.mapcustomer.entity.AccessKey;
import cn.lishiyuan.mapcustomer.entity.SiteConfig;
import cn.lishiyuan.mapcustomer.enums.ExpiredTypeEnum;
import cn.lishiyuan.mapcustomer.exception.BizException;
import cn.lishiyuan.mapcustomer.service.AccessKeyService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("ak")
public class AccessKeyController {


    @Resource
    private AccessKeyService accessKeyService;

    @GetMapping("me")
    public AccountContext.Account me(){
        return accessKeyService.me();
    }

    @GetMapping("generateAccessKey/{type}")
    public AccessKey generateAccessKey(@PathVariable("type") String type){
        ExpiredTypeEnum expiredTypeEnum = ExpiredTypeEnum.fromCode(type);
        if(Objects.isNull(expiredTypeEnum)){
            throw new BizException("类型错误");
        }
        return accessKeyService.generateAccessKey(expiredTypeEnum);
    }

    @GetMapping("updateExpired")
    public AccessKey updateExpired(@RequestParam("type") String type,@RequestParam("id")Long id){
        ExpiredTypeEnum expiredTypeEnum = ExpiredTypeEnum.fromCode(type);
        if(Objects.isNull(expiredTypeEnum)){
            throw new BizException("类型错误");
        }
        return accessKeyService.updateExpired(id,expiredTypeEnum);
    }

    @GetMapping("generateTampAccessKey")
    public AccessKey generateTampAccessKey(){
        return accessKeyService.generateTampAccessKey();
    }

    @GetMapping("deleteAccessKey")
    public void deleteAccessKey(@RequestParam("id") Long id){
        accessKeyService.deleteAccessKey(id);
    }

    @PostMapping("login")
    public AccountContext.Account login(@RequestBody @Valid LoginInfo loginInfo){
        return accessKeyService.login(loginInfo.getAk());
    }

    @GetMapping("logout")
    public void logout(){
        accessKeyService.logout();
    }

    @PostMapping("saveConfig")
    public SiteConfig saveSiteConfig(@RequestBody @Valid AddSiteConfig addSiteConfig){
        return accessKeyService.saveSiteConfig(addSiteConfig);
    }

    @GetMapping("topConfig")
    public SiteConfig topSiteConfig(){
        return accessKeyService.topSiteConfig();
    }

    @PostMapping("list")
    public SimplePage<AccessKey> list(@RequestBody @Valid ListAkCondition condition){
        Page<AccessKey> accessKeys = accessKeyService.listAccessKey(condition);
        return SimplePage.of(accessKeys);
    }

}
