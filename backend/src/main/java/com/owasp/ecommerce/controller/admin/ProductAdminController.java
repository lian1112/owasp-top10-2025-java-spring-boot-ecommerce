package com.owasp.ecommerce.controller.admin;

import com.owasp.ecommerce.dto.ProductDto.*;
import com.owasp.ecommerce.service.AuditLogService;
import com.owasp.ecommerce.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class ProductAdminController {

    private final ProductService productService;
    private final AuditLogService auditLogService;

    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<ProductResponse> products = productService.getAllProducts(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/products/list";
    }

    @GetMapping("/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new ProductRequest());
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/products/form";
    }

    @PostMapping
    public String createProduct(
            @Valid @ModelAttribute("product") ProductRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {

        if (result.hasErrors()) {
            model.addAttribute("categories", productService.getAllCategories());
            return "admin/products/form";
        }

        ProductResponse created = productService.createProduct(request);
        auditLogService.logDataModification("Created product: " + created.getName(), httpRequest);
        redirectAttributes.addFlashAttribute("success", "Product created successfully!");
        return "redirect:/admin/products";
    }

    @GetMapping("/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        ProductResponse product = productService.getProductById(id);
        ProductRequest request = ProductRequest.builder()
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .sku(product.getSku())
                .categoryId(product.getCategoryId())
                .build();
        model.addAttribute("product", request);
        model.addAttribute("productId", id);
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/products/form";
    }

    @PostMapping("/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") ProductRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {

        if (result.hasErrors()) {
            model.addAttribute("productId", id);
            model.addAttribute("categories", productService.getAllCategories());
            return "admin/products/form";
        }

        ProductResponse updated = productService.updateProduct(id, request);
        auditLogService.logDataModification("Updated product: " + updated.getName(), httpRequest);
        redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {
        productService.deleteProduct(id);
        auditLogService.logDataModification("Deleted product ID: " + id, httpRequest);
        redirectAttributes.addFlashAttribute("success", "Product deleted successfully!");
        return "redirect:/admin/products";
    }
}
