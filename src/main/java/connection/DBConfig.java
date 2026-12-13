package connection;

import config.ConfigReader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConfig {

    public Connection connection() throws SQLException {
        return DriverManager.getConnection(ConfigReader.get("db.url"), ConfigReader.get("db.username"), ConfigReader.get("db.password"));
    }
}
