package cn.lishiyuan.mapcustomer.config.filter;

import cn.lishiyuan.mapcustomer.config.ApiWebConfig;
import cn.lishiyuan.mapcustomer.config.context.AccountContext;
import cn.lishiyuan.mapcustomer.config.context.EnvContext;
import cn.lishiyuan.mapcustomer.domain.HttpResponse;
import cn.lishiyuan.mapcustomer.exception.BizException;
import cn.lishiyuan.mapcustomer.utils.HttpUtil;
import cn.lishiyuan.mapcustomer.utils.RedisKeyBuilder;
import com.alibaba.fastjson2.JSON;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


/**
 * 上下文拦截，获取环境信息
 */
@Component
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 3)
public class AccessFilter extends OncePerRequestFilter {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // token
        String token = request.getHeader("token");
        String buildToken = RedisKeyBuilder.buildToken(token);
        String accountStr = stringRedisTemplate.opsForValue().get(buildToken);
        // 从redis获取token数据
        if(StringUtils.isNotBlank(accountStr)){
            AccountContext.Account account = JSON.parseObject(accountStr, AccountContext.Account.class);
            AccountContext.set(account);

            if(LocalDateTime.now().isAfter(account.getExpired())){
                stringRedisTemplate.delete(buildToken);
                // 授权已过期
                HttpResponse httpResponse = new HttpResponse().setCode(HttpResponse.NO_AUTH).setMsg("授权已过期");
                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.getWriter().write(JSON.toJSONString(httpResponse));
                response.getWriter().flush();
                response.getWriter().close();
                return;
            }
        }

        filterChain.doFilter(request, response);


    }

}
