package com.birdfun.filter.handle;

import com.birdfun.exception.BusinessException;
import com.birdfun.utils.JsonUtils;
import com.birdfun.entity.enums.ResponseCodeEnum;
import com.birdfun.entity.vo.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * @author Afish
 * @date 2025/5/2 14:04
 */
@Component
@Slf4j
@Order(-1)
public class GatewayExceptionHandle implements WebExceptionHandler {
    private static final String STATIC_ERROR = "error";

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ResponseVO responseVO = getResponse(ex);
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = response.bufferFactory().wrap(JsonUtils.convertObject2Json(responseVO).getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private ResponseVO getResponse(Throwable ex) {
        ResponseVO responseVO = new ResponseVO();
        responseVO.setStatus(STATIC_ERROR);
        if (ex instanceof ResponseStatusException){
            ResponseStatusException responseStatusException = (ResponseStatusException) ex;
            if (HttpStatus.NOT_FOUND.equals(responseStatusException.getStatus())){
                responseVO.setCode(ResponseCodeEnum.CODE_404.getCode());
                responseVO.setInfo(ResponseCodeEnum.CODE_404.getMsg());
                responseVO.setStatus(STATIC_ERROR);
                return responseVO;
            }else if(HttpStatus.SERVICE_UNAVAILABLE.equals(responseStatusException.getStatus())){
                responseVO.setCode(ResponseCodeEnum.CODE_503.getCode());
                responseVO.setInfo(ResponseCodeEnum.CODE_503.getMsg());
                return responseVO;
            }else {
                responseVO.setCode(responseStatusException.getStatus().value());
                responseVO.setInfo(ResponseCodeEnum.CODE_500.getMsg());
                return responseVO;
            }
        }else if (ex instanceof BusinessException){
            BusinessException businessException = (BusinessException) ex;
            responseVO.setCode(businessException.getCode());
            responseVO.setInfo(businessException.getMessage());
            return responseVO;
        }
        responseVO.setCode(ResponseCodeEnum.CODE_500.getCode());
        responseVO.setInfo(ResponseCodeEnum.CODE_500.getMsg());
        return responseVO;
    }
}
