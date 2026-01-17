package com.owasp.ecommerce.controller.admin;

import com.owasp.ecommerce.model.AuditLog;
import com.owasp.ecommerce.model.OrderStatus;
import com.owasp.ecommerce.repository.OrderRepository;
import com.owasp.ecommerce.repository.ProductRepository;
import com.owasp.ecommerce.repository.UserRepository;
import com.owasp.ecommerce.service.AuditLogService;
import com.owasp.ecommerce.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final AuditLogService auditLogService;

    @GetMapping({ "/", "/dashboard" })
    public String dashboard(Model model, HttpServletRequest request) {
        auditLogService.logAdminAction("Accessed admin dashboard", request);

        // Statistics
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("totalRevenue", orderService.getTotalRevenue());
        model.addAttribute("recentOrdersCount", orderService.getRecentOrdersCount());

        // Recent orders
        Page<?> recentOrders = orderRepository.findAllWithUser(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("recentOrders", recentOrders.getContent());

        // Low stock products
        model.addAttribute("lowStockProducts", productRepository.findByStockQuantityLessThan(10));

        // Security alerts (critical events in last 24 hours)
        model.addAttribute("criticalAlerts", auditLogService.getCriticalEventsCount(24));

        // Recent audit logs
        Page<AuditLog> recentLogs = auditLogService.getAuditLogs(PageRequest.of(0, 10,
                Sort.by(Sort.Direction.DESC, "timestamp")));
        model.addAttribute("recentLogs", recentLogs.getContent());

        return "admin/dashboard";
    }
}
