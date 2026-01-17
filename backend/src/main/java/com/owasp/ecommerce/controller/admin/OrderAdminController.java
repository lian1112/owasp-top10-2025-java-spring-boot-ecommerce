package com.owasp.ecommerce.controller.admin;

import com.owasp.ecommerce.dto.OrderDto.*;
import com.owasp.ecommerce.model.OrderStatus;
import com.owasp.ecommerce.service.AuditLogService;
import com.owasp.ecommerce.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class OrderAdminController {

    private final OrderService orderService;
    private final AuditLogService auditLogService;

    @GetMapping
    public String listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<OrderResponse> orders = orderService.getAllOrders(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders/list";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {

        UpdateOrderStatusRequest request = UpdateOrderStatusRequest.builder()
                .status(status)
                .build();
        OrderResponse updated = orderService.updateOrderStatus(id, request);
        auditLogService.logDataModification(
                "Updated order " + updated.getOrderNumber() + " status to " + status,
                httpRequest);
        redirectAttributes.addFlashAttribute("success", "Order status updated!");
        return "redirect:/admin/orders";
    }
}
