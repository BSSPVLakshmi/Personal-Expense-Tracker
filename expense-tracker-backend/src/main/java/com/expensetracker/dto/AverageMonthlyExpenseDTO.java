package com.expensetracker.dto;

import java.math.BigDecimal;

public class AverageMonthlyExpenseDTO {

    private BigDecimal averageMonthlyExpense;

    public AverageMonthlyExpenseDTO() {
    }

    public AverageMonthlyExpenseDTO(BigDecimal averageMonthlyExpense) {
        this.averageMonthlyExpense = averageMonthlyExpense;
    }

    public BigDecimal getAverageMonthlyExpense() {
        return averageMonthlyExpense;
    }

    public void setAverageMonthlyExpense(BigDecimal averageMonthlyExpense) {
        this.averageMonthlyExpense = averageMonthlyExpense;
    }
}