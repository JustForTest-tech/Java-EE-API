package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletContext;

import dao.WorkersDAO;
import pojo.Workers;
import singleton.DatabaseConnection;

public class WorkersDAO {

	private static WorkersDAO instance;
    private ServletContext servletContext;

    private WorkersDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public static WorkersDAO getInstance(ServletContext servletContext) {
        if (instance == null) {
            instance = new WorkersDAO(servletContext);
        }
        return instance;
    }

    public List<Workers> getWorkers() {
        List<Workers> workers = new ArrayList<>();
        String sql = "SELECT * FROM ouvriers";

        try {
            
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            if (dbConn.getConnection() == null || dbConn.getConnection().isClosed()) {
                dbConn.init(servletContext);
            }

            try (Connection conn = dbConn.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    Workers worker = new Workers();
                    worker.setIdUser(rs.getInt("id_Users"));
                    worker.setName(rs.getString("lastname"));
                    worker.setFirstName(rs.getString("firstname"));
                    worker.setPassword(rs.getString("password"));
                    worker.setMatricule(rs.getString("matricule"));
                    workers.add(worker);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la récupération des ouvriers.", e);
        }
        return workers;
    }
}
