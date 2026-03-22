package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.BookingRequest;
import com.org.airagagent.ugc.dto.ContactRequest;
import com.org.airagagent.ugc.entity.LocalService;
import com.org.airagagent.ugc.entity.Merchant;
import com.org.airagagent.ugc.mapper.BookingMapper;
import com.org.airagagent.ugc.mapper.ContactMapper;
import com.org.airagagent.ugc.mapper.LocalServiceMapper;
import com.org.airagagent.ugc.mapper.MerchantMapper;
import com.org.airagagent.ugc.support.UgcContext;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ServiceService {

    @Resource
    private LocalServiceMapper localServiceMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private BookingMapper bookingMapper;
    @Resource
    private ContactMapper contactMapper;
    @Resource
    private UgcContext ugcContext;

    public PageResponse<LocalService> getRecommendedServices(int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        int total = localServiceMapper.count();
        List<LocalService> list = localServiceMapper.selectPage(offset, limit);
        return new PageResponse<>(list, page, limit, total);
    }

    @Transactional
    public Map<String, Object> bookService(String id, BookingRequest request) {
        if (localServiceMapper.existsById(id) == 0) {
            return Map.of("serviceId", id, "status", "not_found");
        }
        String bookingId = UUID.randomUUID().toString();
        LocalDate bookingDate;
        try {
            bookingDate = request.getDate() == null || request.getDate().isBlank()
                    ? LocalDate.now()
                    : LocalDate.parse(request.getDate());
        } catch (DateTimeParseException e) {
            bookingDate = LocalDate.now();
        }
        bookingMapper.insert(
                bookingId,
                id,
                ugcContext.anonymousUserId(),
                bookingDate,
                request.getTime() == null ? "" : request.getTime(),
                request.getPeople(),
                "pending"
        );
        return Map.of(
                "serviceId", id,
                "bookingId", bookingId,
                "status", "success"
        );
    }

    public PageResponse<Merchant> getMerchants(int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        int total = merchantMapper.count();
        List<Merchant> merchants = merchantMapper.selectPage(offset, limit);
        if (!merchants.isEmpty()) {
            List<String> ids = merchants.stream().map(Merchant::getId).toList();
            var rows = merchantMapper.selectServiceNamesByMerchantIds(ids);
            Map<String, List<String>> byMerchant = new HashMap<>();
            for (var row : rows) {
                byMerchant.computeIfAbsent(row.getMerchantId(), k -> new ArrayList<>()).add(row.getServiceName());
            }
            for (Merchant m : merchants) {
                m.setServices(byMerchant.getOrDefault(m.getId(), List.of()));
            }
        }
        return new PageResponse<>(merchants, page, limit, total);
    }

    @Transactional
    public Map<String, Object> contactMerchant(String id, ContactRequest request) {
        if (merchantMapper.existsById(id) == 0) {
            return Map.of("merchantId", id, "status", "not_found");
        }
        String contactId = UUID.randomUUID().toString();
        contactMapper.insert(contactId, id, ugcContext.anonymousUserId(), request.getMessage());
        return Map.of(
                "merchantId", id,
                "contactId", contactId,
                "status", "success"
        );
    }
}
