package playmatch.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Ouvre la connexion JDBC vers la base MySQL "playmatch". */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/playmatch?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "VOTRE_MOT_DE_PASSE";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
