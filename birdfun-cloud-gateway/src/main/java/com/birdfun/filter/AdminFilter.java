package com.birdfun.filter;

import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.enums.ResponseCodeEnum;
import com.birdfun.exception.BusinessException;
import com.birdfun.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

/**
 * @author Afish
 * @date 2025/5/2 13:57
 */
@Component
@Slf4j
public class AdminFilter extends AbstractGatewayFilterFactory {
    private final static String URL_ACCOUNT = "/account";
    private final static String URL_FILE = "/file";

    @Override
    public GatewayFilter apply(Object config) {
        return ((exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String rowPath = request.getURI().getRawPath();
            if (rowPath.contains(URL_ACCOUNT)) {
                return chain.filter(exchange);
            }
            String token = getToken(request);
            if (rowPath.contains(URL_FILE)) {
                token = getTokenFromCookie(request);
            }
            if (StringTools.isEmpty(token)) {
                throw new BusinessException(ResponseCodeEnum.CODE_901);
            }
            return chain.filter(exchange);
        });
    }

    private String getToken(ServerHttpRequest request) {
        return request.getHeaders().getFirst(Constants.TOKEN_ADMIN);
    }

    private String getTokenFromCookie(ServerHttpRequest request) {
        return request.getCookies().getFirst(Constants.TOKEN_ADMIN).getValue();
    }
}
