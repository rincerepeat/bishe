package com.org.airagagent.ugc.controller;

import com.org.airagagent.ugc.common.ApiResponse;
import com.org.airagagent.ugc.dto.BookingRequest;
import com.org.airagagent.ugc.dto.ContactRequest;
import com.org.airagagent.ugc.service.ServiceService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ServiceController {

    @Resource
    private ServiceService serviceService;

    @GetMapping("/services/recommend")
    public ApiResponse<?> getRecommendedServices(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String preferredType) {
        return ApiResponse.success(serviceService.getRecommendedServices(page, limit, preferredType));
    }

    @PostMapping("/services/book/{id}")
    public ApiResponse<?> bookService(@PathVariable String id, @RequestBody BookingRequest request) {
        return ApiResponse.success("预约成功", serviceService.bookService(id, request));
    }

    @GetMapping("/merchants")
    public ApiResponse<?> getMerchants(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(serviceService.getMerchants(page, limit));
    }

    @PostMapping("/merchants/contact/{id}")
    public ApiResponse<?> contactMerchant(@PathVariable String id, @RequestBody ContactRequest request) {
        return ApiResponse.success("联系成功", serviceService.contactMerchant(id, request));
    }
}
