package databaseproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {

    // 1) PORT YOK, dikkat!
  private static final String URL =
        "jdbc:sqlserver://ZEYNEP;"
      + "instanceName=MSSQLSERVER;"
      + "databaseName=databaseProject;"
      + "encrypt=false;trustServerCertificate=true;";





    // 2) SSMS'te açtığın login bilgileri
    private static final String USER = "dbuser";
    private static final String PASSWORD = "12345";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
