import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final EmployeeDAO employeeDAO = new EmployeeDAO();
    private static final LeaveDAO leaveDAO = new LeaveDAO();
    private static final ReportDAO reportDAO = new ReportDAO();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1:
                        employeeDAO.addDepartment(readText("Department name: "));
                        break;
                    case 2:
                        employeeDAO.listDepartments();
                        employeeDAO.addEmployee(
                                readText("Employee name: "),
                                readText("Email: "),
                                readInt("Department ID: "));
                        break;
                    case 3:
                        employeeDAO.listEmployees();
                        break;
                    case 4:
                        applyLeave();
                        break;
                    case 5:
                        leaveDAO.listPending();
                        break;
                    case 6:
                        decideLeave();
                        break;
                    case 7:
                        reportDAO.departmentSummary();
                        System.out.println();
                        reportDAO.employeeSummary();
                        break;
                    case 8:
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== Employee Leave Management System =====");
        System.out.println("1. Add department");
        System.out.println("2. Add employee");
        System.out.println("3. View employees");
        System.out.println("4. Apply for leave");
        System.out.println("5. View pending requests");
        System.out.println("6. Approve / reject a request");
        System.out.println("7. Leave reports");
        System.out.println("8. Exit");
    }

    private static void applyLeave() throws SQLException {
        int empId = readInt("Employee ID: ");
        try {
            LocalDate start = LocalDate.parse(readText("Start date (YYYY-MM-DD): "));
            LocalDate end = LocalDate.parse(readText("End date (YYYY-MM-DD): "));
            String reason = readText("Reason: ");
            leaveDAO.applyLeave(empId, start, end, reason);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Use the format YYYY-MM-DD.");
        }
    }

    private static void decideLeave() throws SQLException {
        leaveDAO.listPending();
        int requestId = readInt("Request ID: ");
        String answer = readText("Approve or reject? (A/R): ");
        if (answer.equalsIgnoreCase("A")) {
            leaveDAO.decide(requestId, true);
        } else if (answer.equalsIgnoreCase("R")) {
            leaveDAO.decide(requestId, false);
        } else {
            System.out.println("Please enter A or R.");
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
