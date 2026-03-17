package com.example.controller.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/error")
public class CustomErrorController implements ErrorController {
    
    /**
     * Handle 403 - Access Denied
     */
    @GetMapping("/403")
    public String handle403(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("message", "Bạn không có quyền truy cập trang này");
        model.addAttribute("error", "Access Denied");
        return "error/403";
    }
    
    /**
     * Generic error handler
     */
    @GetMapping
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute("javax.servlet.error.status_code");
        Object exception = request.getAttribute("javax.servlet.error.exception");
        
        int statusCode = 500;
        String message = "Đã xảy ra lỗi. Vui lòng thử lại";
        
        if (status != null) {
            statusCode = Integer.parseInt(status.toString());
        }
        
        switch (statusCode) {
            case 403:
                message = "Bạn không có quyền truy cập trang này";
                break;
            case 404:
                message = "Trang không tìm thấy";
                break;
            case 500:
                message = "Lỗi máy chủ. Vui lòng liên hệ hỗ trợ";
                break;
        }
        
        model.addAttribute("status", statusCode);
        model.addAttribute("message", message);
        model.addAttribute("error", exception);
        
        if (statusCode == 403) {
            return "error/403";
        } else if (statusCode == 404) {
            return "error/404";
        }
        
        return "error/error";
    }
}
