import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LeaveDAO {

    // Returns the employee's leave balance, or -1 if the employee does not exist.
    private int getBalance(Connection con, int empId) throws SQLException {
        String sql = "SELECT leave_balance FROM employees WHERE emp_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("leave_balance") : -1;
            }
        }
    }

    public void applyLeave(int empId, LocalDate start, LocalDate end, String reason) throws SQLException {
        if (end.isBefore(start)) {
            System.out.println("End date cannot be before start date.");
            return;
        }
        int days = (int) ChronoUnit.DAYS.between(start, end) + 1;

        try (Connection con = DBConnection.getConnection()) {
            int balance = getBalance(con, empId);
            if (balance == -1) {
                System.out.println("Employee not found.");
                return;
            }
            if (days > balance) {
                System.out.println("Not enough leave balance. Requested " + days + ", available " + balance + ".");
                return;
            }
            String sql = "INSERT INTO leave_requests (emp_id, start_date, end_date, days, reason) "
                       + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, empId);
                ps.setDate(2, Date.valueOf(start));
                ps.setDate(3, Date.valueOf(end));
                ps.setInt(4, days);
                ps.setString(5, reason);
                ps.executeUpdate();
                System.out.println("Leave request submitted (" + days + " day(s)). Status: PENDING.");
            }
        }
    }

    public void listPending() throws SQLException {
        String sql = "SELECT lr.request_id, e.name, lr.start_date, lr.end_date, lr.days, lr.reason "
                   + "FROM leave_requests lr JOIN employees e ON e.emp_id = lr.emp_id "
                   + "WHERE lr.status = 'PENDING' ORDER BY lr.request_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-6s %-18s %-12s %-12s %-5s %s%n",
                    "ReqID", "Employee", "From", "To", "Days", "Reason");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-6d %-18s %-12s %-12s %-5d %s%n",
                        rs.getInt("request_id"), rs.getString("name"),
                        rs.getDate("start_date"), rs.getDate("end_date"),
                        rs.getInt("days"), rs.getString("reason"));
            }
            if (!any) {
                System.out.println("No pending requests.");
            }
        }
    }

    // Approve or reject a PENDING request. Approval also deducts the balance.
    // Both updates run in one transaction so they succeed or fail together.
    public void decide(int requestId, boolean approve) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int empId;
                int days;
                String status;

                String select = "SELECT emp_id, days, status FROM leave_requests "
                              + "WHERE request_id = ? FOR UPDATE";
                try (PreparedStatement ps = con.prepareStatement(select)) {
                    ps.setInt(1, requestId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            System.out.println("Request not found.");
                            return;
                        }
                        empId = rs.getInt("emp_id");
                        days = rs.getInt("days");
                        status = rs.getString("status");
                    }
                }

                if (!"PENDING".equals(status)) {
                    con.rollback();
                    System.out.println("Request is already " + status + ".");
                    return;
                }

                if (approve) {
                    int balance = getBalance(con, empId);
                    if (days > balance) {
                        con.rollback();
                        System.out.println("Cannot approve: employee only has " + balance + " day(s) left.");
                        return;
                    }
                    String deduct = "UPDATE employees SET leave_balance = leave_balance - ? WHERE emp_id = ?";
                    try (PreparedStatement ps = con.prepareStatement(deduct)) {
                        ps.setInt(1, days);
                        ps.setInt(2, empId);
                        ps.executeUpdate();
                    }
                }

                String update = "UPDATE leave_requests SET status = ? WHERE request_id = ?";
                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setString(1, approve ? "APPROVED" : "REJECTED");
                    ps.setInt(2, requestId);
                    ps.executeUpdate();
                }

                con.commit();
                System.out.println("Request " + (approve ? "approved." : "rejected."));
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
