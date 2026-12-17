
package com.expensetracker.controller;
import jakarta.validation.Valid;
import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.dto.ExpenseSummaryDTO;
import com.expensetracker.dto.CategorySummaryDTO;
import com.expensetracker.dto.MonthlySummaryDTO;
import com.expensetracker.dto.HighestCategoryDTO;
import com.expensetracker.dto.AverageMonthlyExpenseDTO;
import jakarta.validation.Valid;
import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.expensetracker.entity.Expense;
import com.expensetracker.service.ExpenseService;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    // Constructor Injection
    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // Get all expenses
    @GetMapping
    public List<ExpenseResponseDTO> getAllExpenses() {
        return expenseService.getAllExpenses();
    }

    // Add new expense
    @PostMapping
    public ResponseEntity<ExpenseResponseDTO> addExpense(
            @Valid @RequestBody ExpenseRequestDTO dto) {

        ExpenseResponseDTO savedExpense = expenseService.addExpense(dto);

        return new ResponseEntity<>(savedExpense, HttpStatus.CREATED);
    }

    // Get expense by ID
    @GetMapping("/{id}")
    public ExpenseResponseDTO getExpenseById(@PathVariable Long id) {
        return expenseService.getExpenseById(id);
    }
    @GetMapping("/category/{category}")
    public List<ExpenseResponseDTO> getExpensesByCategory(
            @PathVariable String category) {

        return expenseService.getExpensesByCategory(category);
    }
    @GetMapping("/date/{date}")
    public List<ExpenseResponseDTO> getExpensesByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return expenseService.getExpensesByDate(date);
    }
    @GetMapping("/search")
    public List<ExpenseResponseDTO> searchExpensesByTitle(
            @RequestParam String title) {

        return expenseService.searchExpensesByTitle(title);
    }
    @GetMapping("/filter")
    public List<ExpenseResponseDTO> filterExpenses(
            @RequestParam String category,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return expenseService.filterExpenses(category, date);
    }
    @GetMapping("/summary")
    public ExpenseSummaryDTO getExpenseSummary() {

        return expenseService.getExpenseSummary();
    }
    @GetMapping("/summary/category")
    public List<CategorySummaryDTO> getCategoryWiseSummary() {
        return expenseService.getCategoryWiseSummary();
    }
    @GetMapping("/summary/monthly")
    public List<MonthlySummaryDTO> getMonthlySummary() {
        return expenseService.getMonthlySummary();
    }
    @GetMapping("/summary/highest-category")
    public HighestCategoryDTO getHighestSpendingCategory() {
        return expenseService.getHighestSpendingCategory();
    }
    @GetMapping("/summary/average-monthly")
    public AverageMonthlyExpenseDTO getAverageMonthlyExpense() {
        return expenseService.getAverageMonthlyExpense();
    }
    // Update expense
    @PutMapping("/{id}")
    public ExpenseResponseDTO updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequestDTO dto) {

        return expenseService.updateExpense(id, dto);
    }

    // Delete expense
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable Long id) {

        expenseService.deleteExpense(id);

        return ResponseEntity.noContent().build();
    }
    
}
