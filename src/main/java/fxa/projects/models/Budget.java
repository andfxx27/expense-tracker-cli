package fxa.projects.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Budget {
    private long id;
    private String description;
    private BigDecimal usedAmount;
    private BigDecimal maxAmount;
    private int year;
    private int month;
}
