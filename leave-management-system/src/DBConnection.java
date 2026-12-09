import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    // Reads credentials from config/db.properties so the password never goes into Git.
    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("config/db.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Cannot read config/db.properties. "
                    + "Copy db.properties.example to db.properties and fill in your details.", e);
        }
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}
