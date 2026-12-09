import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ReportDAO {

    // Department-wise summary: JOINs + GROUP BY
    public void departmentSummary() throws SQLException {
        String sql = "SELECT d.dept_name, COUNT(lr.request_id) AS total_requests, "
                   + "COALESCE(SUM(CASE WHEN lr.status = 'APPROVED' THEN lr.days END), 0) AS approved_days "
                   + "FROM departments d "
                   + "LEFT JOIN employees e ON e.dept_id = d.dept_id "
                   + "LEFT JOIN leave_requests lr ON lr.emp_id = e.emp_id "
                   + "GROUP BY d.dept_id, d.dept_name "
                   + "ORDER BY approved_days DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-16s %-16s %s%n", "Department", "Total Requests", "Approved Days");
            while (rs.next()) {
                System.out.printf("%-16s %-16d %d%n",
                        rs.getString("dept_name"), rs.getInt("total_requests"), rs.getInt("approved_days"));
            }
        }
    }

    // Per-employee approved days with remaining balance: GROUP BY + HAVING
    public void employeeSummary() throws SQLException {
        String sql = "SELECT e.name, d.dept_name, SUM(lr.days) AS approved_days, e.leave_balance "
                   + "FROM employees e "
                   + "JOIN departments d ON d.dept_id = e.dept_id "
                   + "JOIN leave_requests lr ON lr.emp_id = e.emp_id "
                   + "WHERE lr.status = 'APPROVED' "
                   + "GROUP BY e.emp_id, e.name, d.dept_name, e.leave_balance "
                   + "HAVING SUM(lr.days) > 0 "
                   + "ORDER BY approved_days DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-18s %-14s %-14s %s%n", "Employee", "Department", "Approved Days", "Balance");
            while (rs.next()) {
                System.out.printf("%-18s %-14s %-14d %d%n",
                        rs.getString("name"), rs.getString("dept_name"),
                        rs.getInt("approved_days"), rs.getInt("leave_balance"));
            }
        }
    }
}
