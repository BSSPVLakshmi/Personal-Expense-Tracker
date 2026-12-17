import './App.css';
import API from './api';
import {
  PieChart, Pie, Cell, Tooltip, Legend,
  ResponsiveContainer, BarChart, Bar,
  XAxis, YAxis, CartesianGrid
} from 'recharts';
import { useState, useEffect } from 'react';
function App() {
  const [expenses, setExpenses] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({
    title: "",
    amount: "",
    category: "",
    expenseDate: "",
    description: ""
  });
  const [error, setError] = useState(false);
  const [toast, setToast] = useState(null);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [filterCategory, setFilterCategory] = useState("");
  const [filterDate, setFilterDate] = useState("");
  const [summary, setSummary] = useState({ totalExpense: 0, totalCount: 0 });
  const [averageMonthlyExpense, setAverageMonthlyExpense] = useState(0);
  const [categorySummary, setCategorySummary] = useState([]);
  const [monthlySummary, setMonthlySummary] = useState([]);

  const showToast = (message, type = "success") => {
    setToast({ message, type });
    setTimeout(() => {
      setToast(null);
    }, 3000);
  };
  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (
      !formData.title ||
      !formData.amount ||
      !formData.category ||
      !formData.expenseDate
    ) {
      showToast("Please fill all required fields");
      return;
    }
    if (Number(formData.amount) <= 0) {
      showToast("Amount must be greater than zero");
      return;
    }
    try {
      if (editingId !== null) {
        await API.put(`/expenses/${editingId}`, formData);
        showToast("Expense updated successfully!");
        setEditingId(null);
      } else {
        await API.post('/expenses', formData);
        showToast("Expense added successfully!");
      }
      setFormData({
        title: "",
        amount: "",
        category: "",
        expenseDate: "",
        description: ""
      });
      await refreshDashboard();
    } catch (error) {
      console.error("Error saving expense:", error);
      showToast("Failed to save expense.", "error");
    }
  };

  // Calculate total expenses
  const totalExpense = expenses.reduce(
    (total, expense) => total + Number(expense.amount), 0
  );

  // Calculate total transactions
  const totalTransactions = expenses.length;
  // Calculate average monthly expense
  const uniqueMonths = new Set(
    expenses.map((expense) => expense.expenseDate.slice(0, 7))
  );
  const calculatedAverageMonthlyExpense =
    uniqueMonths.size > 0
      ? totalExpense / uniqueMonths.size
      : 0;
  const handleDelete = async (id) => {
    const confirmDelete = window.confirm(
      "Are you sure you want to delete this expense?"
    );

    if (!confirmDelete) {
      return;
    }
    try {
      await API.delete(`/expenses/${id}`);
      showToast("Expense deleted successfully!");
      await refreshDashboard();

    } catch (error) {
      showToast("Failed to delete expense.", "error");
    }
  };
  const handleEdit = (expense) => {
    setEditingId(expense.id);
    setFormData({
      title: expense.title,
      amount: expense.amount,
      category: expense.category,
      expenseDate: expense.expenseDate,
      description: expense.description
    });
  };
  const handleCancelEdit = () => {
    setEditingId(null);
    setFormData({
      title: "",
      amount: "",
      category: "",
      expenseDate: "",
      description: ""
    });
  };
  const filteredExpenses = expenses.filter((expense) => {
    const matchesSearch = expense.title
      .toLowerCase()
      .includes(searchTerm.toLowerCase());
    const matchesCategory =
      filterCategory === "" ||
      expense.category === filterCategory;
    const matchesDate =
      filterDate === "" ||
      expense.expenseDate === filterDate;
    return matchesSearch && matchesCategory && matchesDate;
  });

  const fetchExpenses = async () => {
    try {
      setLoading(true);
      setError(false);
      const response = await API.get('/expenses');
      setExpenses(response.data);

    } catch (error) {
      setError(true);
      showToast("Failed to load expenses.", "error");
    } finally {
      setLoading(false);
    }
  };

  const fetchSummary = async () => {
    try {
      const summaryResponse = await API.get('/expenses/summary');
      setSummary(summaryResponse.data);
      const averageResponse = await API.get(
        '/expenses/summary/average-monthly'
      );
      setAverageMonthlyExpense(
        averageResponse.data.averageMonthlyExpense
      );
    } catch (error) {
      console.error("Error fetching summary:", error);
    }
  };
  const fetchDetailedSummary = async () => {
    try {
      const categoryResponse = await API.get(
        '/expenses/summary/category'
      );
      setCategorySummary(categoryResponse.data);
      const monthlyResponse = await API.get(
        '/expenses/summary/monthly'
      );
      setMonthlySummary(monthlyResponse.data);
      setCategorySummary(categoryResponse.data);
    } catch (error) {
      console.error("Error fetching detailed summary:", error);
    }
  };
  const refreshDashboard = async () => {
    await Promise.all([
      fetchExpenses(),
      fetchSummary(),
      fetchDetailedSummary()
    ]);
  };

  useEffect(() => {
    refreshDashboard();
  }, []);

  return (
    <div className="app-container">
      {toast && (
        <div className={`toast ${toast.type}`}>
          {toast.message}
        </div>
      )}
      <header className="navbar">
        <h2>Expense Tracker</h2>
        <p>Welcome! Manage your money wisely.</p>
      </header>
      <main className="dashboard">
        <h2>Dashboard</h2>
        <div className="summary-container">
          <div className="summary-card">
            <h3>Total Expenses</h3>
            <p>₹{Number(summary.totalExpense).toFixed(2)}</p>
          </div>

          <div className="summary-card">
            <h3>Total Transactions</h3>
            <p>{summary.totalCount}</p>
          </div>

          <div className="summary-card">
            <h3>Average Monthly Expense</h3>
            <p>₹{Number(averageMonthlyExpense).toFixed(2)}</p>
          </div>
        </div>


        {/* Add Expense Section */}
        <div className="expense-section">
          <h2>Add New Expense</h2>
          <form className="expense-form" onSubmit={handleSubmit}>
            <input
              type="text"
              name="title"
              placeholder="Expense Title"
              value={formData.title}
              onChange={handleChange}
            />

            <input
              type="number"
              name="amount"
              placeholder="Amount"
              value={formData.amount}
              onChange={handleChange}
            />

            <select
              name="category"
              value={formData.category}
              onChange={handleChange}
            >
              <option value="">Select Category</option>
              <option value="FOOD">Food</option>
              <option value="TRAVEL">Travel</option>
              <option value="SHOPPING">Shopping</option>
              <option value="EDUCATION">Education</option>
              <option value="OTHERS">Others</option>
            </select>

            <input
              type="date"
              name="expenseDate"
              value={formData.expenseDate}
              onChange={handleChange}
            />
            <textarea
              name="description"
              placeholder="Description"
              value={formData.description}
              onChange={handleChange}
            />
            <button type="submit">
              {editingId !== null ? "Update Expense" : "Add Expense"}
            </button>

            {editingId !== null && (
              <button
                type="button"
                onClick={handleCancelEdit}
              >
                Cancel
              </button>
            )}

          </form>
        </div>

        {/* Recent Expenses Section */}
        <div className="expense-section">

          <h2>Recent Expenses</h2>

          <div className="filter-container">

            <input
              type="text"
              placeholder="Search by title..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />

            <select
              value={filterCategory}
              onChange={(e) => setFilterCategory(e.target.value)}
            >
              <option value="">All Categories</option>
              <option value="FOOD">Food</option>
              <option value="TRAVEL">Travel</option>
              <option value="SHOPPING">Shopping</option>
              <option value="EDUCATION">Education</option>
              <option value="OTHERS">Others</option>
            </select>
            <input
              type="date"
              value={filterDate}
              onChange={(e) => setFilterDate(e.target.value)}
            />
            <button
              type="button"
              onClick={() => {
                setSearchTerm("");
                setFilterCategory("");
                setFilterDate("");
              }}
            >
              Clear Filters
            </button>

          </div>
          {/* Category-wise Summary */}
          <div className="expense-section">

            <h2>Category-wise Expense Summary</h2>

            <table className="expense-table">
              <thead>
                <tr>
                  <th>Category</th>
                  <th>Total Amount</th>
                </tr>
              </thead>

              <tbody>
                {categorySummary.length === 0 ? (
                  <tr>
                    <td colSpan="2">No category data available.</td>
                  </tr>
                ) : (
                  categorySummary.map((item, index) => (
                    <tr key={index}>
                      <td>{item.category}</td>
                      <td>₹{Number(item.totalAmount).toFixed(2)}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>

          </div>

          {/* Category-wise Pie Chart */}
          <div className="expense-section">

            <h2>Expenses by Category</h2>

            {categorySummary.length === 0 ? (
              <p>No category data available.</p>
            ) : (
              <ResponsiveContainer width="100%" height={350}>
                <PieChart>
                  <Pie
                    data={categorySummary}
                    dataKey="totalAmount"
                    nameKey="category"
                    cx="50%"
                    cy="50%"
                    outerRadius={110}
                    label={({ name, value }) =>
                      `${name}: ₹${Number(value).toFixed(2)}`
                    }
                  >
                    {categorySummary.map((entry, index) => {
                      const colors = [
                        "#c33aed",
                        "#c438bf",
                        "#C084FC",
                        "#D8B4FE",
                        "#f41ded",
                        "#e48fdf"
                      ];

                      return (
                        <Cell
                          key={entry.category}
                          fill={colors[index % colors.length]}
                        />
                      );
                    })}
                  </Pie>

                  <Tooltip formatter={(value) => `₹${Number(value).toFixed(2)}`} />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            )}

          </div>
          {/* Monthly Summary */}
          <div className="expense-section">

            <h2>Monthly Expense Summary</h2>

            <table className="expense-table">
              <thead>
                <tr>
                  <th>Year</th>
                  <th>Month</th>
                  <th>Total Amount</th>
                </tr>
              </thead>
              <tbody>
                {monthlySummary.length === 0 ? (
                  <tr>
                    <td colSpan="3">No monthly data available.</td>
                  </tr>
                ) : (
                  monthlySummary.map((item, index) => (
                    <tr key={index}>
                      <td>{item.year}</td>
                      <td>{new Date(item.year, item.month - 1).toLocaleString("en-IN", { month: "long" })}</td>
                      <td>₹{Number(item.totalAmount).toFixed(2)}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
          {/* Monthly Expense Bar Chart */}
          <div className="expense-section">
            <h2>Monthly Expense Comparison</h2>
            {monthlySummary.length === 0 ? (
              <p>No monthly data available.</p>
            ) : (
              <ResponsiveContainer width="100%" height={350}>
                <BarChart
                  data={monthlySummary.map((item) => ({
                    ...item,
                    monthName: new Date(
                      item.year,
                      item.month - 1
                    ).toLocaleString("en-IN", {
                      month: "short",
                      year: "numeric"
                    })
                  }))}
                >
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="monthName" />
                  <YAxis
                    tickFormatter={(value) => `₹${value}`}
                  />
                  <Tooltip
                    formatter={(value) =>
                      `₹${Number(value).toFixed(2)}`
                    }
                  />
                  <Legend />
                  <Bar
                    dataKey="totalAmount"
                    name="Monthly Expenses"
                    fill="#724972"
                    radius={[8, 8, 0, 0]}
                  />
                </BarChart>
              </ResponsiveContainer>
            )}
          </div>
          <table className="expense-table">
            <thead>
              <tr>
                <th>Title</th>
                <th>Amount</th>
                <th>Category</th>
                <th>Date</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="5" className="loading-message">
                    Loading expenses...
                  </td>
                </tr>
              ) : error ? (
                <tr>
                  <td colSpan="5" className="error-message">
                    Unable to load expenses. Please check your backend connection.
                  </td>
                </tr>
              ) : filteredExpenses.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ textAlign: "center", padding: "20px" }}>
                    {expenses.length === 0
                      ? "No expenses added yet."
                      : "No matching expenses found."}
                  </td>
                </tr>
              ) : (
                filteredExpenses.map((expense) => (
                  <tr key={expense.id}>
                    <td>{expense.title}</td>
                    <td>₹{Number(expense.amount).toFixed(2)}</td>
                    <td>{expense.category}</td>
                    <td>{expense.expenseDate}</td>
                    <td>
                      <button
                        type="button"
                        onClick={() => handleEdit(expense)}
                      >
                        Edit
                      </button>
                      <button
                        type="button"
                        onClick={() => handleDelete(expense.id)}
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </main>
    </div>
  );
}
export default App;

