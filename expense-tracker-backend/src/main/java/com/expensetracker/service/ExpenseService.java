
package com.expensetracker.service;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;

import com.expensetracker.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import com.expensetracker.entity.Expense;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.dto.ExpenseSummaryDTO;
import com.expensetracker.dto.CategorySummaryDTO;
import com.expensetracker.dto.MonthlySummaryDTO;
import com.expensetracker.dto.HighestCategoryDTO;
import com.expensetracker.dto.AverageMonthlyExpenseDTO;
import java.math.RoundingMode;
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    // Constructor Injection
    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    // Get all expenses
    public List<ExpenseResponseDTO> getAllExpenses() {

        return expenseRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // Add a new expense
    public ExpenseResponseDTO addExpense(ExpenseRequestDTO dto) {

        Expense expense = mapToEntity(dto);

        Expense savedExpense = expenseRepository.save(expense);

        return mapToResponseDTO(savedExpense);
    }

    // Get expense by ID
    public ExpenseResponseDTO getExpenseById(Long id) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Expense not found with ID: " + id));

        return mapToResponseDTO(expense);
    }
    // Update an existing expense
    public ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO dto) {

        Expense existingExpense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Expense not found with ID: " + id));

        existingExpense.setTitle(dto.getTitle());
        existingExpense.setAmount(dto.getAmount());
        existingExpense.setCategory(dto.getCategory());
        existingExpense.setExpenseDate(dto.getExpenseDate());
        existingExpense.setDescription(dto.getDescription());

        Expense updatedExpense = expenseRepository.save(existingExpense);

        return mapToResponseDTO(updatedExpense);
    }
    // Delete an expense
    public void deleteExpense(Long id) {

        Expense existingExpense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Expense not found with ID: " + id));

        expenseRepository.delete(existingExpense);
    }
    private Expense mapToEntity(ExpenseRequestDTO dto) {

        Expense expense = new Expense();

        expense.setTitle(dto.getTitle());
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setExpenseDate(dto.getExpenseDate());
        expense.setDescription(dto.getDescription());

        return expense;
    }

    private ExpenseResponseDTO mapToResponseDTO(Expense expense) {

        return new ExpenseResponseDTO(
            expense.getId(),
            expense.getTitle(),
            expense.getAmount(),
            expense.getCategory(),
            expense.getExpenseDate(),
            expense.getDescription()
        );
    }
    public List<ExpenseResponseDTO> getExpensesByCategory(String category) {

        return expenseRepository.findByCategoryIgnoreCase(category)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }
    public List<ExpenseResponseDTO> getExpensesByDate(LocalDate date) {

        return expenseRepository.findByExpenseDate(date)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }
    public List<ExpenseResponseDTO> searchExpensesByTitle(String title) {

        return expenseRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }
    public List<ExpenseResponseDTO> filterExpenses(
            String category, LocalDate date) {

        return expenseRepository
                .findByCategoryIgnoreCaseAndExpenseDate(category, date)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }
    public ExpenseSummaryDTO getExpenseSummary() {

        BigDecimal total = expenseRepository.calculateTotalExpense();

        Long count = expenseRepository.countTotalExpenses();

        return new ExpenseSummaryDTO(total, count);
    }
    public List<CategorySummaryDTO> getCategoryWiseSummary() {

        return expenseRepository.getCategoryWiseExpenses()
                .stream()
                .map(row -> new CategorySummaryDTO(
                        (String) row[0],
                        (BigDecimal) row[1]
                ))
                .toList();
    }
    public List<MonthlySummaryDTO> getMonthlySummary() {

        return expenseRepository.getMonthlyExpenses()
                .stream()
                .map(row -> new MonthlySummaryDTO(
                        ((Number) row[0]).intValue(),
                        ((Number) row[1]).intValue(),
                        (BigDecimal) row[2]
                ))
                .toList();
    }
    public HighestCategoryDTO getHighestSpendingCategory() {

        List<Object[]> results =
                expenseRepository.getHighestSpendingCategory();

        if (results.isEmpty()) {
            return null;
        }

        Object[] row = results.get(0);

        return new HighestCategoryDTO(
                (String) row[0],
                (BigDecimal) row[1]
        );
    }
    public AverageMonthlyExpenseDTO getAverageMonthlyExpense() {

        List<Object[]> monthlyExpenses =
                expenseRepository.getMonthlyExpenses();

        if (monthlyExpenses.isEmpty()) {
            return new AverageMonthlyExpenseDTO(BigDecimal.ZERO);
        }

        BigDecimal total = monthlyExpenses.stream()
                .map(row -> (BigDecimal) row[2])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal average = total.divide(
                BigDecimal.valueOf(monthlyExpenses.size()),
                2,
                RoundingMode.HALF_UP
        );

        return new AverageMonthlyExpenseDTO(average);
    }
}
