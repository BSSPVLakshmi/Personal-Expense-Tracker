package com.expensetracker.dto;

import java.math.BigDecimal;

public class MonthlySummaryDTO {

    private Integer year;
    private Integer month;
    private BigDecimal totalAmount;

    public MonthlySummaryDTO() {
    }

    public MonthlySummaryDTO(Integer year, Integer month, BigDecimal totalAmount) {
        this.year = year;
        this.month = month;
        this.totalAmount = totalAmount;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
