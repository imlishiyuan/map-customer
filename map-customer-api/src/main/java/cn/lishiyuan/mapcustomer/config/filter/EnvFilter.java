package cn.lishiyuan.mapcustomer.config.filter;

import cn.lishiyuan.mapcustomer.config.context.EnvContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


/**
 * 上下文拦截，获取环境信息
 */
@Component
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class EnvFilter extends OncePerRequestFilter {

    @Value("${spring.profiles.active}")
    private String profile;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 商户号
        Map<String, String> stringMap = new HashMap<>();
        stringMap.put(EnvContext.PROFILE,profile);

        EnvContext envContext = new EnvContext(stringMap);
        EnvContext.ENV.set(envContext);

        filterChain.doFilter(request, response);

    }

}
