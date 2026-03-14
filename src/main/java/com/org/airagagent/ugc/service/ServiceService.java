package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.BookingRequest;
import com.org.airagagent.ugc.dto.ContactRequest;
import com.org.airagagent.ugc.entity.LocalService;
import com.org.airagagent.ugc.entity.Merchant;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ServiceService {
    
    private final Map<String, LocalService> services = new HashMap<>();
    private final Map<String, Merchant> merchants = new HashMap<>();
    
    public ServiceService() {
        initSampleData();
    }
    
    private void initSampleData() {
        String[] serviceNames = {"美食探店", "休闲娱乐", "购物逛街", "旅游出行", 
                                  "健康养生", "教育培训", "宠物服务", "家居装修"};
        String[] serviceDescriptions = {
            "品尝当地美食，享受美味佳肴",
            "放松身心，享受休闲时光",
            "尽情购物，发现好物",
            "探索世界，体验不同文化",
            "关注健康，享受生活",
            "学习成长，提升自我",
            "宠物护理，让爱宠更健康",
            "打造温馨家园，享受美好生活"
        };
        
        for (int i = 1; i <= 12; i++) {
            LocalService service = new LocalService();
            service.setId(String.valueOf(i));
            service.setName(serviceNames[(i - 1) % serviceNames.length]);
            service.setDescription(serviceDescriptions[(i - 1) % serviceDescriptions.length]);
            service.setImage("https://picsum.photos/300/200?random=" + (i + 100));
            service.setPrice("¥" + (100 + i * 50));
            service.setRating(3.5 + new Random().nextDouble() * 1.5);
            services.put(service.getId(), service);
        }
        
        for (int i = 1; i <= 6; i++) {
            Merchant merchant = new Merchant();
            merchant.setId(String.valueOf(i));
            merchant.setName("商家" + i);
            merchant.setDescription("这是一家专业的本地服务商家，提供优质的服务体验");
            merchant.setServices(Arrays.asList("服务" + (i * 2 - 1), "服务" + (i * 2)));
            merchants.put(merchant.getId(), merchant);
        }
    }
    
    public PageResponse<LocalService> getRecommendedServices(int page, int limit) {
        List<LocalService> serviceList = new ArrayList<>(services.values());
        
        int total = serviceList.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, serviceList.size());
        
        return new PageResponse<>(
                serviceList.subList(start, end),
                page,
                limit,
                total
        );
    }
    
    public Map<String, Object> bookService(String id, BookingRequest request) {
        return Map.of(
                "serviceId", id,
                "bookingId", UUID.randomUUID().toString(),
                "status", "success"
        );
    }
    
    public PageResponse<Merchant> getMerchants(int page, int limit) {
        List<Merchant> merchantList = new ArrayList<>(merchants.values());
        
        int total = merchantList.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, merchantList.size());
        
        return new PageResponse<>(
                merchantList.subList(start, end),
                page,
                limit,
                total
        );
    }
    
    public Map<String, Object> contactMerchant(String id, ContactRequest request) {
        return Map.of(
                "merchantId", id,
                "contactId", UUID.randomUUID().toString(),
                "status", "success"
        );
    }
}
