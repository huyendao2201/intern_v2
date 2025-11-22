package org.internshipmanagement.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@Slf4j
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object requestUri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        
        // Log error details
        log.error("Error occurred - Status: {}, URI: {}, Exception: {}, Message: {}", 
                  status, requestUri, exception, message);
        
        // Check if this is a login error redirect (avoid redirect loop)
        String currentPath = request.getRequestURI();
        if (!currentPath.equals("/login")) {
            String queryString = request.getQueryString();
            if (queryString != null && queryString.contains("error=true")) {
                log.warn("Login error detected, redirecting to login page");
                return "redirect:/login?error=true";
            }
        }
        
        if (status != null) {
            try {
                Integer statusCode = Integer.valueOf(status.toString());
                
                if (statusCode == HttpStatus.NOT_FOUND.value()) {
                    log.warn("404 error: {}", requestUri);
                    return "error/404";
                } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                    log.error("500 error: {}", requestUri);
                    model.addAttribute("error", "Đã xảy ra lỗi máy chủ");
                    if (message != null) {
                        model.addAttribute("message", message.toString());
                    }
                    return "error";
                } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
                    log.warn("403 error: {}", requestUri);
                    model.addAttribute("error", "Bạn không có quyền truy cập trang này");
                    return "error";
                } else if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
                    log.warn("401 error: {}", requestUri);
                    model.addAttribute("error", "Bạn cần đăng nhập để truy cập trang này");
                    return "error";
                }
            } catch (NumberFormatException e) {
                log.error("Invalid status code format: {}", status);
            }
        }
        
        // Handle null status (common with OAuth2 errors)
        if (status == null && requestUri != null) {
            String uri = requestUri.toString();
            if ((uri.contains("/login") || uri.contains("/oauth2")) && !currentPath.equals("/login")) {
                log.warn("OAuth2/login error detected, redirecting to login page");
                return "redirect:/login?error=true";
            }
        }
        
        // Default error handling
        String errorMessage = "Đã xảy ra lỗi";
        if (message != null) {
            errorMessage = message.toString();
        } else if (exception != null) {
            errorMessage = "Đã xảy ra lỗi: " + exception.getClass().getSimpleName();
        }
        
        model.addAttribute("error", errorMessage);
        return "error";
    }
}
