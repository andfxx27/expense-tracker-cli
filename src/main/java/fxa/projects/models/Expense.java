package fxa.projects.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Expense {
    private long id;
    private String description;
    private BigDecimal amount;
    private ExpenseCategory category;
    private Instant createdDate;
}
