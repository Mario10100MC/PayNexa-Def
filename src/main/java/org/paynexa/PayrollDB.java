package org.paynexa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PayrollDB {

    public record PayrollItem(
        int id,
        int payrollId,
        String type,   // "ALLOWANCE" or "DEDUCTION"
        String name,
        double amount
    ) {}

    public record CategoryExtreme(
        String category,
        double highestAmount,
        String highestEmployee,
        double lowestAmount,
        String lowestEmployee
    ) {}

    public record PayrollRecord(
        int id,
        String employeeId,
        String employeeName,
        String department,
        String position,
        String payPeriodStart,
        String payPeriodEnd,
        double basicSalary,
        double allowances,
        double deductions,
        double grossPay,
        double netPay,
        String generatedAt,
        List<PayrollItem> items
    ) {}

    public static void initialize() {
        String payrollSql = """
            CREATE TABLE IF NOT EXISTS payroll (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            employee_id TEXT NOT NULL,
            pay_period_start TEXT NOT NULL,
            pay_period_end TEXT NOT NULL,
            basic_salary REAL NOT NULL CHECK (basic_salary >= 0),
            allowances REAL NOT NULL DEFAULT 0 CHECK (allowances >= 0),
            deductions REAL NOT NULL DEFAULT 0 CHECK (deductions >= 0),
            gross_pay REAL NOT NULL,
            net_pay REAL NOT NULL,
            generated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (employee_id)
            REFERENCES employees(employee_id)
            ON DELETE CASCADE,
            UNIQUE(employee_id, pay_period_start, pay_period_end)
            );
            """;

        String itemsSql = """
            CREATE TABLE IF NOT EXISTS payroll_items (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            payroll_id INTEGER NOT NULL,
            item_type TEXT NOT NULL CHECK (item_type IN ('ALLOWANCE', 'DEDUCTION')),
            item_name TEXT NOT NULL,
            amount REAL NOT NULL CHECK (amount >= 0),
            FOREIGN KEY (payroll_id)
            REFERENCES payroll(id)
            ON DELETE CASCADE
            );
            """;

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(payrollSql);
            stmt.execute(itemsSql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize payroll database.", e);
        }
    }

    public static boolean addPayroll(
        String employeeId,
        String startDate,
        String endDate,
        double basicSalary,
        double allowances,
        double deductions) {

        List<PayrollItem> items = new ArrayList<>();
        if (allowances > 0) {
            items.add(new PayrollItem(0, 0, "ALLOWANCE", "General Allowance", allowances));
        }
        if (deductions > 0) {
            items.add(new PayrollItem(0, 0, "DEDUCTION", "General Deduction", deductions));
        }

        return addPayrollWithItems(employeeId, startDate, endDate, basicSalary, items);
    }
    
    public static boolean addPayrollWithItems(
        String employeeId,
        String startDate,
        String endDate,
        double basicSalary,
        List<PayrollItem> items) {

        if (employeeId == null || employeeId.isBlank()
            || startDate == null || startDate.isBlank()
            || endDate == null || endDate.isBlank()
            || basicSalary < 0 || !Double.isFinite(basicSalary)) {
            return false;
        }

        double totalAllowances = 0;
        double totalDeductions = 0;

        if (items != null) {
            for (PayrollItem item : items) {
                if (item.name() == null || item.name().isBlank()
                    || item.amount() < 0 || !Double.isFinite(item.amount())) {
                    return false;
                }
                if ("ALLOWANCE".equalsIgnoreCase(item.type())) {
                    totalAllowances += item.amount();
                } else if ("DEDUCTION".equalsIgnoreCase(item.type())) {
                    totalDeductions += item.amount();
                }
            }
        }

        double grossPay = basicSalary + totalAllowances;
        double netPay = grossPay - totalDeductions;

        if (!Double.isFinite(grossPay) || !Double.isFinite(netPay) || netPay < 0) {
            return false;
        }

        String insertPayrollSql = """
            INSERT INTO payroll (
            employee_id, pay_period_start, pay_period_end,
            basic_salary, allowances, deductions,
            gross_pay, net_pay
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?);
            """;

        String insertItemSql = """
            INSERT INTO payroll_items (payroll_id, item_type, item_name, amount)
            VALUES (?, ?, ?, ?);
            """;

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(
                insertPayrollSql, Statement.RETURN_GENERATED_KEYS)) {

                pstmt.setString(1, employeeId.trim().toUpperCase());
                pstmt.setString(2, startDate.trim());
                pstmt.setString(3, endDate.trim());
                pstmt.setDouble(4, basicSalary);
                pstmt.setDouble(5, totalAllowances);
                pstmt.setDouble(6, totalDeductions);
                pstmt.setDouble(7, grossPay);
                pstmt.setDouble(8, netPay);

                if (pstmt.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }

                int payrollId;
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return false;
                    }
                    payrollId = keys.getInt(1);
                }

                if (items != null && !items.isEmpty()) {
                    try (PreparedStatement itemStmt = conn.prepareStatement(insertItemSql)) {
                        for (PayrollItem item : items) {
                            itemStmt.setInt(1, payrollId);
                            itemStmt.setString(2, item.type().toUpperCase());
                            itemStmt.setString(3, item.name().trim());
                            itemStmt.setDouble(4, item.amount());
                            itemStmt.addBatch();
                        }
                        itemStmt.executeBatch();
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                if (e.getErrorCode() == 19) {
                    return false;
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving payroll with items.", e);
        }
    }

    public static List<PayrollItem> getItemsForPayroll(int payrollId) {
        String sql = "SELECT id, payroll_id, item_type, item_name, amount FROM payroll_items WHERE payroll_id = ?;";
        List<PayrollItem> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, payrollId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new PayrollItem(
                        rs.getInt("id"),
                        rs.getInt("payroll_id"),
                        rs.getString("item_type"),
                        rs.getString("item_name"),
                        rs.getDouble("amount")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading payroll items.", e);
        }
        return list;
    }

    public static List<PayrollRecord> getAllPayroll() {
        String sql = """
            SELECT
            p.id, p.employee_id, e.full_name, e.department, e.position,
            p.pay_period_start, p.pay_period_end,
            p.basic_salary, p.allowances, p.deductions,
            p.gross_pay, p.net_pay, p.generated_at
            FROM payroll p
            INNER JOIN employees e ON e.employee_id = p.employee_id
            ORDER BY p.id DESC;
            """;

        List<PayrollRecord> records = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                records.add(new PayrollRecord(
                    id,
                    rs.getString("employee_id"),
                    rs.getString("full_name"),
                    rs.getString("department"),
                    rs.getString("position"),
                    rs.getString("pay_period_start"),
                    rs.getString("pay_period_end"),
                    rs.getDouble("basic_salary"),
                    rs.getDouble("allowances"),
                    rs.getDouble("deductions"),
                    rs.getDouble("gross_pay"),
                    rs.getDouble("net_pay"),
                    rs.getString("generated_at"),
                    getItemsForPayroll(id)
                ));
            }
            return records;
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving payroll records.", e);
        }
    }

    public static List<PayrollRecord> getEmployeePayroll(String employeeId) {
        String sql = """
            SELECT
            p.id, p.employee_id, e.full_name, e.department, e.position,
            p.pay_period_start, p.pay_period_end,
            p.basic_salary, p.allowances, p.deductions,
            p.gross_pay, p.net_pay, p.generated_at
            FROM payroll p
            INNER JOIN employees e ON e.employee_id = p.employee_id
            WHERE p.employee_id = ?
            ORDER BY p.id DESC;
            """;
        List records = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, employeeId.trim().toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    records.add(new PayrollRecord(
                        id,
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("department"),
                        rs.getString("position"),
                        rs.getString("pay_period_start"),
                        rs.getString("pay_period_end"),
                        rs.getDouble("basic_salary"),
                        rs.getDouble("allowances"),
                        rs.getDouble("deductions"),
                        rs.getDouble("gross_pay"),
                        rs.getDouble("net_pay"),
                        rs.getString("generated_at"),
                        getItemsForPayroll(id)
                    ));
                }
            }
            return records;
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving employee payroll.", e);
        }
    }
    /**
            * Checks Highest and Lowest compensation across each payroll category.
            */
    public static List getCompensationExtremes() {
        Map<String, String> categories = new LinkedHashMap<>();
        categories.put("Basic Salary", "basic_salary");
        categories.put("Total Allowances", "allowances");
        categories.put("Total Deductions", "deductions");
        categories.put("Gross Pay", "gross_pay");
        categories.put("Net Pay", "net_pay");
        List results = new ArrayList<>();
        try (Connection conn = Database.getConnection()) {
            for (Map.Entry<String, String> entry : categories.entrySet()) {
                String label = entry.getKey();
                String col = entry.getValue();
                String highSql = """
                    SELECT p.%s AS val, e.full_name
                    FROM payroll p
                    INNER JOIN employees e ON e.employee_id = p.employee_id
                    ORDER BY p.%s DESC, p.id DESC LIMIT 1;
                    """.formatted(col, col);
                String lowSql = """
                    SELECT p.%s AS val, e.full_name
                    FROM payroll p
                    INNER JOIN employees e ON e.employee_id = p.employee_id
                    ORDER BY p.%s ASC, p.id DESC LIMIT 1;
                    """.formatted(col, col);
                double highVal = 0;
                String highEmp = "—";
                double lowVal = 0;
                String lowEmp = "—";
                try (Statement st = conn.createStatement();
                     ResultSet rsHigh = st.executeQuery(highSql)) {
                    if (rsHigh.next()) {
                        highVal = rsHigh.getDouble("val");
                        highEmp = rsHigh.getString("full_name");
                    }
                }
                try (Statement st = conn.createStatement();
                     ResultSet rsLow = st.executeQuery(lowSql)) {
                    if (rsLow.next()) {
                        lowVal = rsLow.getDouble("val");
                        lowEmp = rsLow.getString("full_name");
                    }
                }
                results.add(new CategoryExtreme(label, highVal, highEmp, lowVal, lowEmp));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating compensation extremes.", e);
        }
        return results;
    }
    public static boolean deletePayroll(int id) {
        String sql = "DELETE FROM payroll WHERE id = ?;";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting payroll record.", e);
        }
    }
}
