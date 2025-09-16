
package singleton;

import com.zaxxer.hikari.HikariConfig;

import com.zaxxer.hikari.HikariDataSource;

import javax.servlet.ServletContext;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private HikariDataSource dataSource;

    
    private DatabaseConnection() {}

    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    
    public void init(ServletContext context) {
        if (dataSource == null) {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:oracle:thin:@//" + context.getInitParameter("oracle.ip") + ":" + context.getInitParameter("oracle.port") + "/" + context.getInitParameter("oracle.service"));
            config.setUsername(context.getInitParameter("oracle.username"));
            config.setPassword(context.getInitParameter("oracle.password"));
            config.setDriverClassName("oracle.jdbc.driver.OracleDriver");
            config.setMaximumPoolSize(10); 

            dataSource = new HikariDataSource(config);
        }
    }

    
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new IllegalStateException("DataSource is not initialized.");
        }
        return dataSource.getConnection();
    }
}
