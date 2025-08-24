package com.globalti.transferencia.security;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Ponto de entrada para tratamento de erros de autenticação JWT.
 * 
 * @author Erion Maia
 * @version 1.0.0
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                        AuthenticationException authException) throws IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        String jsonResponse = String.format(
            "{\"error\":\"Não autorizado\",\"message\":\"%s\",\"path\":\"%s\"}",
            authException.getMessage(),
            request.getRequestURI()
        );
        
        response.getWriter().write(jsonResponse);
    }
}
