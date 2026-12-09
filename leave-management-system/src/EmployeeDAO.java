import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EmployeeDAO {

    public void addDepartment(String name) throws SQLException {
        String sql = "INSERT INTO departments (dept_name) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println("Department added.");
        }
    }

    public void listDepartments() throws SQLException {
        String sql = "SELECT dept_id, dept_name FROM departments ORDER BY dept_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-5s %s%n", "ID", "Department");
            while (rs.next()) {
                System.out.printf("%-5d %s%n", rs.getInt("dept_id"), rs.getString("dept_name"));
            }
        }
    }

    public void addEmployee(String name, String email, int deptId) throws SQLException {
        String sql = "INSERT INTO employees (name, email, dept_id) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, deptId);
            ps.executeUpdate();
            System.out.println("Employee added.");
        }
    }

    public void listEmployees() throws SQLException {
        String sql = "SELECT e.emp_id, e.name, e.email, d.dept_name, e.leave_balance "
                   + "FROM employees e JOIN departments d ON d.dept_id = e.dept_id "
                   + "ORDER BY e.emp_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-5s %-20s %-26s %-14s %s%n", "ID", "Name", "Email", "Department", "Balance");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-26s %-14s %d%n",
                        rs.getInt("emp_id"), rs.getString("name"), rs.getString("email"),
                        rs.getString("dept_name"), rs.getInt("leave_balance"));
            }
        }
    }
}
