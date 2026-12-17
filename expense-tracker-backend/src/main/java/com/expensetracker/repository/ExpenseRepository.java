
package com.expensetracker.repository;

import java.util.List;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;

import com.expensetracker.entity.Expense;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
	List<Expense> findByCategoryIgnoreCase(String category);
	List<Expense> findByExpenseDate(LocalDate expenseDate);
	List<Expense> findByTitleContainingIgnoreCase(String title);

	@Query("SELECT e FROM Expense e WHERE UPPER(e.category) = UPPER(:category) AND e.expenseDate = :expenseDate")
	List<Expense> findByCategoryIgnoreCaseAndExpenseDate(
	        String category, LocalDate expenseDate);
	@Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e")
	BigDecimal calculateTotalExpense();

	@Query("SELECT COUNT(e) FROM Expense e")
	Long countTotalExpenses();
	@Query("SELECT e.category, SUM(e.amount) FROM Expense e GROUP BY e.category")
	List<Object[]> getCategoryWiseExpenses();
	@Query("""
		    SELECT YEAR(e.expenseDate), MONTH(e.expenseDate), SUM(e.amount)
		    FROM Expense e
		    GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate)
		    ORDER BY YEAR(e.expenseDate), MONTH(e.expenseDate)
		""")
		List<Object[]> getMonthlyExpenses();

		@Query("""
			    SELECT e.category, SUM(e.amount)
			    FROM Expense e
			    GROUP BY e.category
			    ORDER BY SUM(e.amount) DESC
			""")
			List<Object[]> getHighestSpendingCategory();
	
			@Query("""
				    SELECT AVG(monthlyTotal)
				    FROM (
				        SELECT SUM(e.amount) AS monthlyTotal
				        FROM Expense e
				        GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate)
				    ) 
				""")
				BigDecimal getAverageMonthlyExpense();

}

