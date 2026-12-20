package com.hadith.services.security;

import java.io.IOException;
import java.time.Instant;

import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SecurityErrorHandlers {

    private void write(HttpServletRequest req, HttpServletResponse res, int status, String message) throws IOException{
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        String path = req.getRequestURI().replace("\\", "\\").replace("\"", "\\\"");
        res.getWriter().write("{\"status\":false, \"error\":[\""+message+"\"], \"path\":\""+path+"\", \"timestamp\":\"" + Instant.now() + "\"}");
    }

    public AuthenticationEntryPoint entryPoint() {
        return (req, res, ex) -> write(req, res, 401, "Autentikasi diperlukan atau token tidak valid");
    }

    public AccessDeniedHandler accessDenied(){
        return (req, res, ex) -> write(req, res, 403, "Anda tidak memiliki akses");
    }
}
