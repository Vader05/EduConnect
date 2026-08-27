package com.educonnect.api.interceptor;

import com.educonnect.api.context.AppContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class AppHeaderInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String term = request.getHeader("X-Academic-Term");
        if (term != null) {
            AppContextHolder.set(term);
            log.info("X-Academic-Term capturado: {}", term);
        } else {
            log.info("Petición sin X-Academic-Term {} {}", request.getMethod(), request.getRequestURI());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AppContextHolder.clear();
        log.info("AppContextHolder limpiado");
    }
}
