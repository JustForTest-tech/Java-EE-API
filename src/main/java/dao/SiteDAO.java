package dao;import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletContext;
import oracle.jdbc.OracleTypes;
import pojo.Machine;
import pojo.MaintenanceManager;
import pojo.Site;
import pojo.Workers;
import pojo.Zone;
import singleton.DatabaseConnection;

public class SiteDAO {

    private static SiteDAO instance;
    private ServletContext servletContext;

    public SiteDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public static SiteDAO getInstance(ServletContext servletContext) {
        if (instance == null) {
            instance = new SiteDAO(servletContext);
        }
        return instance;
    }

    public Site getSiteCity(int userType) throws Exception {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        CallableStatement stmt = null;
        System.out.println("matricule: " + userType);
        
        ResultSet siteResultSet = null;
        ResultSet zoneResultSet = null;
        ResultSet machineResultSet = null;
        ResultSet workerResultSet = null;
        ResultSet managerResultSet = null;

        try {
            
            stmt = conn.prepareCall("{ call GET_USER_SITE(?, ?, ?, ?, ?, ?) }");

            
            stmt.setInt(1, userType);

            
            stmt.registerOutParameter(2, OracleTypes.CURSOR);
            stmt.registerOutParameter(3, OracleTypes.CURSOR);
            stmt.registerOutParameter(4, OracleTypes.CURSOR);
            stmt.registerOutParameter(5, OracleTypes.CURSOR);
            stmt.registerOutParameter(6, OracleTypes.CURSOR);

            
            stmt.execute();

           
            siteResultSet = (ResultSet) stmt.getObject(2);
            zoneResultSet = (ResultSet) stmt.getObject(3);
            machineResultSet = (ResultSet) stmt.getObject(4);
            workerResultSet = (ResultSet) stmt.getObject(5);
            managerResultSet = (ResultSet) stmt.getObject(6);

            
            Site site = null;
            if (siteResultSet.next()) {
                int idSite = siteResultSet.getInt("id_site");
                String city = siteResultSet.getString("City");
                site = new Site(city, idSite);
            }

           
            while (zoneResultSet.next()) {
                int zoneId = zoneResultSet.getInt("id_Zone");
                String colorCode = zoneResultSet.getString("Color_code");
                String letter = zoneResultSet.getString("Letter");
                Zone zone = new Zone(zoneId, colorCode, letter);
                site.addZone(zone);
            }

            
            while (machineResultSet.next()) {
                int machineId = machineResultSet.getInt("id_Machine");
                String status = machineResultSet.getString("status");
                String typeMachine = machineResultSet.getString("TypeMachine");
                Machine machine = new Machine(machineId, status, typeMachine);
                site.addMachine(machine);
            }

            
            while (workerResultSet.next()) {
                int workerId = workerResultSet.getInt("id_Users");
                String firstName = workerResultSet.getString("FirstName");
                String lastName = workerResultSet.getString("LastName");
                String matricule = workerResultSet.getString("Matricule");
                Workers worker = new Workers(workerId, firstName, lastName, matricule);
                site.addWorker(worker);
            }

            
            while (managerResultSet.next()) {
                int managerId = managerResultSet.getInt("id_Users");
                String firstName = managerResultSet.getString("FirstName");
                String lastName = managerResultSet.getString("LastName");
                String matricule = managerResultSet.getString("Matricule");
                MaintenanceManager manager = new MaintenanceManager(managerId, firstName, lastName, matricule);
                site.addMaintenanceManagers(manager);
            }
         
            System.out.println("Site Information:");
            System.out.println("City: " + site.getCity());
            System.out.println("Site ID: " + site.getIdSite());

            
            System.out.println("\nZones:");
            for (Zone zone : site.getZones()) {
                System.out.println("Zone ID: " + zone.getIdZone() + ", Color: " + zone.getCode() + ", Letter: " + zone.getLetter());
            }

            System.out.println("\nMachines:");
            for (Machine machine : site.getMachines()) {
                System.out.println("Machine ID: " + machine.getId_machine() + ", Status: " + machine.getStatus() + ", Type: " + machine.getTypeMachine());
            }

            System.out.println("\nWorkers:");
            for (Workers worker : site.getWorkers()) {
                System.out.println("Worker ID: " + worker.getIdUser() + ", First Name: " + worker.getFirstName() + ", First Name: " + worker.getFirstName() + ", Matricule: " + worker.getMatricule());
            }

            System.out.println("\nMaintenance Managers:");
            for (MaintenanceManager manager : site.getMaintenanceManagers()) {
                System.out.println("Manager ID: " + manager.getIdUser() + ", First Name: " + manager.getFirstName() + ", First Name: " + manager.getFirstName() + ", Matricule: " + manager.getMatricule());
            }


            return site;

        } catch (SQLException e) {
            throw new Exception("Erreur lors de l'exécution de la procédure GET_USER_SITE", e);
        } finally {
            
            if (siteResultSet != null) siteResultSet.close();
            if (zoneResultSet != null) zoneResultSet.close();
            if (machineResultSet != null) machineResultSet.close();
            if (workerResultSet != null) workerResultSet.close();
            if (managerResultSet != null) managerResultSet.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
}

