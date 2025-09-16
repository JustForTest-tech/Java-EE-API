package singleton;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class DatabaseInitializationListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DatabaseConnection.getInstance().init(sce.getServletContext());
        } catch (Exception e) {
            throw new RuntimeException("Échec de l'initialisation de la base de données", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}