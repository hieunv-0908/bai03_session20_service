package app.product.ex03.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSummaryDTO {
    @JsonProperty("total_spent")
    private Double totalSpent;

    @JsonProperty("purchased_items")
    private List<String> purchasedItems;
}

