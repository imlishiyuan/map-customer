package cn.lishiyuan.mapcustomer.service;

import cn.lishiyuan.mapcustomer.config.admin.AdminProperties;
import cn.lishiyuan.mapcustomer.config.biz.AbstractService;
import cn.lishiyuan.mapcustomer.config.context.AccountContext;
import cn.lishiyuan.mapcustomer.domain.HttpResponse;
import cn.lishiyuan.mapcustomer.domain.req.AddSiteConfig;
import cn.lishiyuan.mapcustomer.domain.req.ListAkCondition;
import cn.lishiyuan.mapcustomer.entity.AccessKey;
import cn.lishiyuan.mapcustomer.entity.QAccessKey;
import cn.lishiyuan.mapcustomer.entity.SiteConfig;
import cn.lishiyuan.mapcustomer.enums.ExpiredTypeEnum;
import cn.lishiyuan.mapcustomer.exception.BizException;
import cn.lishiyuan.mapcustomer.repository.AccessKeyRepository;
import cn.lishiyuan.mapcustomer.repository.SiteConfigRepository;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import cn.lishiyuan.mapcustomer.utils.RedisKeyBuilder;
import cn.lishiyuan.mapcustomer.utils.StringUtil;
import com.alibaba.fastjson2.JSON;
import com.querydsl.core.types.dsl.BooleanExpression;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AccessKeyService extends AbstractService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private SiteConfigRepository siteConfigRepository;

    @Resource
    private AccessKeyRepository accessKeyRepository;

    @Resource
    private AdminProperties adminProperties;

    public SiteConfig saveSiteConfig(AddSiteConfig addSiteConfig) {
        // 校验权限，管理员才能生成
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        // 超级用户id
        if (!Objects.equals(adminProperties.getSuperAk(),me.getAccount().getAk())) {
            throw new BizException("权限不足");
        }

        SiteConfig top = siteConfigRepository.findFirstByDelIsFalseOrderByCreateTimeDesc();
        SiteConfig siteConfig = new SiteConfig();
        BeanUtils.copyProperties(addSiteConfig, siteConfig);
        siteConfig.setDel(false);
        siteConfig.setCreateTime(LocalDateTime.now());

        if (top != null) {
            siteConfig.setId(IdGenerator.snowFlakeId());
            siteConfig.setBeforeId(top.getId());
            // 删除上一个文件
            top.setDel(true);
            siteConfigRepository.save(top);
        }

        return siteConfigRepository.save(siteConfig);
    }

    public SiteConfig topSiteConfig() {
        return siteConfigRepository.findFirstByDelIsFalseOrderByCreateTimeDesc();
    }

    // 生成零时access_key
    public AccessKey generateTampAccessKey() {
        // 只有未登录的匿名用户才能与允许生成
        AccountContext me = AccountContext.me();
        if (Objects.nonNull(me)) {
            throw new BizException("不允许持有多个授权码");
        }

        // 校验库存
        String tempAkCount = RedisKeyBuilder.buildTempAkCount();

        String used = stringRedisTemplate.opsForValue().get(tempAkCount);
        if (StringUtils.isBlank(used)) {
            used = "0";
        }
        SiteConfig top = siteConfigRepository.findFirstByDelIsFalseOrderByCreateTimeDesc();

        int usedInt = Integer.parseInt(used);
        if(usedInt >= top.getTempAk()){
            throw new BizException("今日临时授权码已全部发放");
        }
        // 根据配置生成key
        AccessKey accessKey = new AccessKey();
        String generateTempAk = StringUtil.generateTempAk();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expire = now.plusDays(1);

        accessKey.setAk(generateTempAk);
        accessKey.setCreateTime(now);
        accessKey.setName("临时授权码");
        accessKey.setId(IdGenerator.snowFlakeId());
        accessKey.setDel(false);
        accessKey.setTemp(true);
        accessKey.setExpired(expire);
        // 入库
        accessKeyRepository.save(accessKey);
        // 返回
        usedInt++;
        stringRedisTemplate.opsForValue().set(tempAkCount, String.valueOf(usedInt));

        return accessKey;
    }

    // 生成零时access_key
    public Page<AccessKey> listAccessKey(ListAkCondition condition) {
        // 校验权限，管理员才能生成
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        // 超级用户id
        if (!me.getAccount().isAdmin()) {
            throw new BizException("权限不足");
        }

        QAccessKey accessKey = QAccessKey.accessKey;

        PageRequest pageRequest = PageRequest.of(condition.getPageNum() - 1, condition.getPageSize(), Sort.by(Sort.Order.desc(accessKey.expired.getMetadata().getName())));


        BooleanExpression expression = accessKey.del.isFalse();

        if (Objects.nonNull(condition.getId())){
            expression = expression.and(accessKey.id.eq(condition.getId()));
        }

        if (StringUtils.isNotBlank(condition.getName())){
            expression = expression.and(accessKey.name.contains(condition.getName()));
        }

        return accessKeyRepository.findAll(expression,pageRequest);
    }

    // 生成一年的access_key
    // 生成零时access_key
    public AccessKey generateAccessKey(ExpiredTypeEnum expiredTypeEnum) {
        // 校验权限，管理员才能生成
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        // 超级用户id
        if (!Objects.equals(adminProperties.getSuperAk(),me.getAccount().getAk())) {
            throw new BizException("权限不足");
        }
        // 根据配置生成key
        AccessKey accessKey = new AccessKey();
        String generateAk = StringUtil.generateAk();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expire;
        if(expiredTypeEnum == ExpiredTypeEnum.YEAR){
            expire = now.plusYears(1);
        }else {
            expire = now.plusMonths(1);
        }

        accessKey.setAk(generateAk);
        accessKey.setCreateTime(now);
        accessKey.setName("user_"+ RandomStringUtils.randomAlphanumeric(6));
        accessKey.setId(IdGenerator.snowFlakeId());
        accessKey.setDel(false);
        accessKey.setTemp(false);
        accessKey.setExpired(expire);
        // 入库
        accessKeyRepository.save(accessKey);
        // 返回
        return accessKey;
    }

    @Transactional(rollbackFor = Exception.class)
    public AccessKey updateExpired(Long id, ExpiredTypeEnum expiredTypeEnum){
        // 校验权限，管理员才能生成
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        // 超级用户id
        if (!Objects.equals(adminProperties.getSuperAk(),me.getAccount().getAk())) {
            throw new BizException("权限不足");
        }

        Optional<AccessKey> optionalAccessKey = accessKeyRepository.findById(id);

        if (optionalAccessKey.isEmpty()) {
            throw new BizException("账号不存在");
        }

        AccessKey accessKey = optionalAccessKey.get();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expired = accessKey.getExpired();
        // 如果还未过期，在原来的基础上加
        if(expired.isAfter(now)){
            if(expiredTypeEnum == ExpiredTypeEnum.YEAR){
                expired = expired.plusYears(1);
            }else {
                expired = expired.plusMonths(1);
            }
        }else {
            if(expiredTypeEnum == ExpiredTypeEnum.YEAR){
                expired = now.plusYears(1);
            }else {
                expired = now.plusMonths(1);
            }
        }

        accessKey.setExpired(expired);

        accessKeyRepository.save(accessKey);
        return accessKey;
    }

    // 作废一个key
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccessKey(Long id) {
        // 校验权限，管理员才能作废
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        // 超级用户id
        if (!Objects.equals(adminProperties.getSuperAk(),me.getAccount().getAk())) {
            throw new BizException("权限不足");
        }

        QAccessKey accessKey = QAccessKey.accessKey;

        Optional<AccessKey> byId = accessKeyRepository.findById(id);
        if (byId.isEmpty()) {
            return;
        }
        AccessKey key = byId.get();
        long execute = jpaQueryFactory.update(accessKey)
                .set(accessKey.del,true)
                .where(accessKey.id.eq(id))
                .execute();
        String buildAkToken = RedisKeyBuilder.buildAkToken(key.getAk());
        String token = stringRedisTemplate.opsForValue().getAndDelete(buildAkToken);
        if (StringUtils.isNotBlank(token)) {
            String buildToken = RedisKeyBuilder.buildToken(token);
            stringRedisTemplate.delete(buildToken);
        }
    }

    public void logout(){
        // 校验权限，管理员才能作废
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        String buildAkToken = RedisKeyBuilder.buildAkToken(me.getAccount().getAk());
        String token = stringRedisTemplate.opsForValue().get(buildAkToken);
        if(StringUtils.equals(token,me.getAccount().getToken())){
            stringRedisTemplate.delete(buildAkToken);
        }
        String buildToken = RedisKeyBuilder.buildToken(me.getAccount().getToken());
        stringRedisTemplate.delete(buildToken);
    }

    // 登录
    public AccountContext.Account login(String ak){
        // 校验格式
        if (Objects.isNull(ak)) {
            throw new BizException("授权码错误");
        }
        // 库中查询
        String uuid = IdGenerator.uuid();

        String buildToken = RedisKeyBuilder.buildToken(uuid);

        // 超级用户
        if (Objects.equals(adminProperties.getSuperAk(),ak)) {
            String buildAkToken = RedisKeyBuilder.buildAkToken(ak);
            String oldBuildToken = stringRedisTemplate.opsForValue().getAndDelete(buildAkToken);

            AccountContext.Account account = new AccountContext.Account();
            account.setId(IdGenerator.snowFlakeId());
            account.setDel(false);
            account.setAdmin(true);
            account.setExpired(LocalDateTime.now().plusYears(99));
            account.setName("super");
            account.setCreateTime(LocalDateTime.now());
            account.setAk(ak);
            account.setToken(uuid);
            // 构建key，进入redis
            // 首先删除旧token
            if (StringUtils.isNotBlank(oldBuildToken)) {
                stringRedisTemplate.delete(oldBuildToken);
            }
            // 一天后过期
            stringRedisTemplate.opsForValue().set(buildAkToken,buildToken,1, TimeUnit.DAYS);
            stringRedisTemplate.opsForValue().set(buildToken, JSON.toJSONString(account),1, TimeUnit.DAYS);

            return account;
        }else if(!ak.startsWith("temp") && !ak.startsWith("ak")){
            throw new BizException("授权码格式错误");
        }

        AccessKey accessKey = accessKeyRepository.findByAkAndDelIsFalseAndExpiredGreaterThan(ak, LocalDateTime.now());

        if(Objects.isNull(accessKey)){
            throw new BizException("授权码不存在");
        }

        String buildAkToken = RedisKeyBuilder.buildAkToken(accessKey.getAk());
        String oldBuildToken = stringRedisTemplate.opsForValue().getAndDelete(buildAkToken);

        AccountContext.Account account = new AccountContext.Account();
        BeanUtils.copyProperties(accessKey, account);
        account.setToken(uuid);
        // 构建key，进入redis
        // 首先删除旧token
        if (StringUtils.isNotBlank(oldBuildToken)) {
            stringRedisTemplate.delete(oldBuildToken);
        }
        // 一天后过期
        stringRedisTemplate.opsForValue().set(buildAkToken,buildToken,1, TimeUnit.DAYS);
        stringRedisTemplate.opsForValue().set(buildToken, JSON.toJSONString(account),1, TimeUnit.DAYS);

        account.setAk("");
        return account;
    }

    public AccountContext.Account me(){
        AccountContext me = AccountContext.me();
        if(Objects.isNull(me)){
            throw new BizException(HttpResponse.NO_AUTH,"未登录");
        }
        AccountContext.Account account = me.getAccount();
        account.setAk("");
        return account;
    }

    public void reset(){

        String tempAkCount = RedisKeyBuilder.buildTempAkCount();
        stringRedisTemplate.delete(tempAkCount);

    }


}
