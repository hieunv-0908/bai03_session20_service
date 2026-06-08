package app.product.ex03.service;

import app.product.ex03.dto.OrderSummaryDTO;
import app.product.ex03.entity.PurchaseOrder;
import app.product.ex03.repository.PurchaseOrderRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderSummaryService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public OrderSummaryService(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public OrderSummaryDTO getOrderSummary(Long userId) {
        // Retrieve all purchase orders for the current user
        List<PurchaseOrder> orders = purchaseOrderRepository.findByUserId(userId);

        // Filter only COMPLETED orders and calculate total spent using Stream API
        Double totalSpent = orders.stream()
                .filter(order -> order.getStatus() == PurchaseOrder.OrderStatus.COMPLETED)
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice().doubleValue())
                .sum();

        // Get distinct product names from COMPLETED orders using Stream API
        List<String> purchasedItems = orders.stream()
                .filter(order -> order.getStatus() == PurchaseOrder.OrderStatus.COMPLETED)
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .toList();

        return OrderSummaryDTO.builder()
                .totalSpent(totalSpent)
                .purchasedItems(purchasedItems)
                .build();
    }
}

