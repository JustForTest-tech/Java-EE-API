package dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.ServletContext;

import singleton.DatabaseConnection;

public class UserDAO {

	private static UserDAO instance;
    private ServletContext servletContext;

    public UserDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public static UserDAO getInstance(ServletContext servletContext) {
        if (instance == null) {
            instance = new UserDAO(servletContext);
        }
        return instance;
    }
    public int validateUser(String matricule, String password) {
        Connection connection = null;
        CallableStatement callableStatement = null;

        try {
            System.out.println("----------------------------------------------------");
            System.out.println("Dans UserDAO.validateUser");
            System.out.println("Matricule : " + matricule + " | Password : " + password);
            System.out.println("----------------------------------------------------");

            
            connection = DatabaseConnection.getInstance().getConnection();

            
            callableStatement = connection.prepareCall("{CALL VALIDATE_USER(?, ?, ?)}");

            
            callableStatement.setString(1, matricule);
            callableStatement.setString(2, password);

            
            callableStatement.registerOutParameter(3, java.sql.Types.NUMERIC); // Type d'utilisateur

            
            callableStatement.execute();

            
            int userType = callableStatement.getInt(3);

            
            switch (userType) {
                case 1:
                    System.out.println("Utilisateur de type Ouvrier.");
                    break;
                case 2:
                    System.out.println("Utilisateur de type Responsable Maintenance.");
                    break;
                case 3:
                    System.out.println("Utilisateur de type Service Achat.");
                    break;
                default:
                    System.out.println("Utilisateur non trouvé.");
                    break;
            }

            return userType;

        } catch (SQLException e) {
            e.printStackTrace();
            return -1; 
        } finally {
            
            try {
                if (callableStatement != null) callableStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public Integer getUserIdByMatricule(int userType, String matricule) {
        String sql = "{ CALL GET_USER_ID_BY_MATRICULE(?, ?, ?) }"; 
        Integer userId = null;

        try {
            
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            if (dbConn.getConnection() == null || dbConn.getConnection().isClosed()) {
                dbConn.init(servletContext);
            }

            try (Connection conn = dbConn.getConnection();
                 CallableStatement stmt = conn.prepareCall(sql)) {

                
                stmt.setInt(1, userType);
                stmt.setString(2, matricule);

            
                stmt.registerOutParameter(3, java.sql.Types.INTEGER);

                
                stmt.execute();

                
                userId = stmt.getInt(3);
                if (stmt.wasNull()) {
                    userId = null;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'exécution de la procédure GET_USER_ID_BY_MATRICULE.", e);
        }

        return userId;
    }

}
