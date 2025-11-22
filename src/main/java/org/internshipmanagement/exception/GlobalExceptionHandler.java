package org.internshipmanagement.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Bỏ qua lỗi cho các static resource không tồn tại (như favicon.ico, robots.txt, etc.)
     * Đây là lỗi phổ biến và không ảnh hưởng đến chức năng của ứng dụng
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleNoResourceFoundException(NoResourceFoundException e) {
        // Chỉ log ở mức debug để tránh làm nhiễu log
        String resourcePath = e.getResourcePath();
        if (resourcePath != null && 
            (resourcePath.equals("/favicon.ico") || 
             resourcePath.startsWith("/.well-known/") ||
             resourcePath.equals("/robots.txt"))) {
            log.debug("Static resource not found: {}", resourcePath);
        } else {
            log.warn("Resource not found: {}", resourcePath);
        }
        // Không cần return view vì đã có @ResponseStatus
    }

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException e, RedirectAttributes redirectAttributes) {
        log.error("Runtime exception occurred", e);
        redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        return "redirect:/";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, Model model) {
        log.error("Exception occurred", e);
        model.addAttribute("error", "Đã xảy ra lỗi: " + e.getMessage());
        return "error";
    }
}

