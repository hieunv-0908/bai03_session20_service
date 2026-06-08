package app.product.ex03.controller;

import app.product.ex03.dto.OrderSummaryDTO;
import app.product.ex03.entity.AppUser;
import app.product.ex03.service.OrderSummaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/orders")
public class OrderController {

    private final OrderSummaryService orderSummaryService;

    public OrderController(OrderSummaryService orderSummaryService) {
        this.orderSummaryService = orderSummaryService;
    }

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryDTO> getOrderSummary() {
        try {
            AppUser user = (AppUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            OrderSummaryDTO summary = orderSummaryService.getOrderSummary(user.getId());
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}

