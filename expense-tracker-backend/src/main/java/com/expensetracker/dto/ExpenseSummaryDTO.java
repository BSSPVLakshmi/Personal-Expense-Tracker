
package com.expensetracker.dto;

import java.math.BigDecimal;

public class ExpenseSummaryDTO {

    private BigDecimal totalExpense;
    private Long totalCount;

    public ExpenseSummaryDTO() {
    }

    public ExpenseSummaryDTO(BigDecimal totalExpense, Long totalCount) {
        this.totalExpense = totalExpense;
        this.totalCount = totalCount;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }
}

