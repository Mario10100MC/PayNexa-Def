package org.paynexa;
  
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

  public class PayrollDB {
  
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
              String generatedAt
      ) {}
  
      public static void initialize() {
  
          String sql = """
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
  
          try (Connection conn = Database.getConnection();
               Statement stmt = conn.createStatement()) {
  
              stmt.execute(sql);
  
          } catch (SQLException e) {
              throw new RuntimeException(
                      "Failed to initialize payroll database.", e);
          }
      }
  
      public static boolean addPayroll(
              String employeeId,
              String startDate,
              String endDate,
              double basicSalary,
              double allowances,
              double deductions) {
  
          if (employeeId == null || employeeId.isBlank()
                  || startDate == null || startDate.isBlank()
                  || endDate == null || endDate.isBlank()
                  || basicSalary < 0
                  || allowances < 0
                  || deductions < 0
                  || !Double.isFinite(basicSalary)
                  || !Double.isFinite(allowances)
                  || !Double.isFinite(deductions)) {
              return false;
          }
  
          double grossPay = basicSalary + allowances;
          double netPay = grossPay - deductions;
  
          if (!Double.isFinite(grossPay) || !Double.isFinite(netPay)
                  || netPay < 0) {
              return false;
          }
  
          String sql = """
              INSERT INTO payroll (
                  employee_id, pay_period_start, pay_period_end,
                  basic_salary, allowances, deductions,
                  gross_pay, net_pay
              )
              VALUES (?, ?, ?, ?, ?, ?, ?, ?);
              """;
  
          try (Connection conn = Database.getConnection();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {
  
              pstmt.setString(1, employeeId.trim().toUpperCase());
              pstmt.setString(2, startDate.trim());
              pstmt.setString(3, endDate.trim());
              pstmt.setDouble(4, basicSalary);
              pstmt.setDouble(5, allowances);
              pstmt.setDouble(6, deductions);
              pstmt.setDouble(7, grossPay);
              pstmt.setDouble(8, netPay);
  
              return pstmt.executeUpdate() == 1;
  
          } catch (SQLException e) {
              if (e.getErrorCode() == 19) {
                  return false;
              }
  
              throw new RuntimeException("Error saving payroll.", e);
          }
      }
  
      public static List<PayrollRecord> getAllPayroll() {
  
          String sql = """
              SELECT
                  p.id,
                  p.employee_id,
                  e.full_name,
                  e.department,
                  e.position,
                  p.pay_period_start,
                  p.pay_period_end,
                  p.basic_salary,
                  p.allowances,
                  p.deductions,
                  p.gross_pay,
                  p.net_pay,
                  p.generated_at
              FROM payroll p
              INNER JOIN employees e
                  ON e.employee_id = p.employee_id
              ORDER BY p.id DESC;
              """;
  
          List<PayrollRecord> records = new ArrayList<>();
  
          try (Connection conn = Database.getConnection();
               Statement stmt = conn.createStatement();
               ResultSet rs = stmt.executeQuery(sql)) {
  
              while (rs.next()) {
                  records.add(new PayrollRecord(
                          rs.getInt("id"),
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
                          rs.getString("generated_at")
                  ));
              }
  
              return records;
  
          } catch (SQLException e) {
              throw new RuntimeException(
                      "Error retrieving payroll records.", e);
          }
      }
  
      public static List<PayrollRecord> getEmployeePayroll(
              String employeeId) {
  
          String sql = """
              SELECT
                  p.id,
                  p.employee_id,
                  e.full_name,
                  e.department,
                  e.position,
                  p.pay_period_start,
                  p.pay_period_end,
                  p.basic_salary,
                  p.allowances,
                  p.deductions,
                  p.gross_pay,
                  p.net_pay,
                  p.generated_at
              FROM payroll p
              INNER JOIN employees e
                  ON e.employee_id = p.employee_id
              WHERE p.employee_id = ?
              ORDER BY p.id DESC;
              """;
  
          List<PayrollRecord> records = new ArrayList<>();
  
          try (Connection conn = Database.getConnection();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {
  
              pstmt.setString(1, employeeId.trim().toUpperCase());
  
              try (ResultSet rs = pstmt.executeQuery()) {
  
                  while (rs.next()) {
                      records.add(new PayrollRecord(
                              rs.getInt("id"),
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
                              rs.getString("generated_at")
                      ));
                  }
              }
  
              return records;
  
          } catch (SQLException e) {
              throw new RuntimeException(
                      "Error retrieving employee payroll.", e);
          }
      }
  
      public static boolean deletePayroll(int id) {
  
          String sql = "DELETE FROM payroll WHERE id = ?;";
  
          try (Connection conn = Database.getConnection();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {
  
              pstmt.setInt(1, id);
              return pstmt.executeUpdate() == 1;
  
          } catch (SQLException e) {
              throw new RuntimeException(
                      "Error deleting payroll record.", e);
          }
      }
  }


