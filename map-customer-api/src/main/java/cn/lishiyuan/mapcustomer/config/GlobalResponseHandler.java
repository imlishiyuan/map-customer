package cn.lishiyuan.mapcustomer.config;
import cn.lishiyuan.mapcustomer.domain.HttpResponse;
import cn.lishiyuan.mapcustomer.exception.BizException;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice
@Slf4j
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

    @ExceptionHandler(BizException.class)
    @ResponseBody
    public HttpResponse bizExceptionHandler(BizException e) {
        log.error("业务异常：{}", e.getMessage(), e);
        return new HttpResponse().setCode(e.getCode()).setMsg(e.getMsg()).setData(e.getData());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public HttpResponse exceptionHandler(MethodArgumentNotValidException e) {
        log.error("参数校验异常：{}", e.getMessage(), e);
        return new HttpResponse().setCode(HttpResponse.ERROR).setMsg(e.getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public HttpResponse exceptionHandler(Exception e) {
        log.error("业务异常：{}", e.getMessage(), e);
        return new HttpResponse().setCode(HttpResponse.ERROR).setMsg("服务内部错误");
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {

        if(body instanceof HttpResponse){
            log.info("response:{}", JSON.toJSONString(body));
            return body;
        }
        if(selectedConverterType == StringHttpMessageConverter.class && body instanceof String){
            log.info("response:{}", body);
            return body;
        }
        HttpResponse success = new HttpResponse().setCode(200).setData(body).setMsg("success");
        String jsonString = JSON.toJSONString(success);
        log.info("response:{}", jsonString);

        return selectedConverterType == StringHttpMessageConverter.class ?  jsonString: success;
    }
}
