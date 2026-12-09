package hospital;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates JDBC connections to MySQL. CHANGE USER and PASSWORD to match your MySQL setup. */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";          // <-- your MySQL username
    private static final String PASSWORD = "vijay";      // <-- your MySQL password

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
