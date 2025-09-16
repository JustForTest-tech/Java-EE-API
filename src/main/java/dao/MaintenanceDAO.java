package dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletContext;

import enums.ColorCode;
import enums.MachineType;
import enums.MaintenanceStatus;
import enums.OperatingStatus;
import pojo.Machine;
import pojo.Maintenance;
import pojo.MaintenanceManager;
import pojo.Site;
import pojo.Workers;
import pojo.Zone;
import singleton.DatabaseConnection;
import oracle.jdbc.OracleTypes;

public class MaintenanceDAO {

	private static MaintenanceDAO instance;
	private ServletContext servletContext;

	public MaintenanceDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public static MaintenanceDAO getInstance(ServletContext servletContext) {
        if (instance == null) {
            instance = new MaintenanceDAO(servletContext);
        }
        return instance;
    }

    
    public List<Maintenance> getMaintenancesByWorker(int idOuvrier) throws SQLException {
        List<Maintenance> maintenances = new ArrayList<>();
        String sql = "{call GetMaintenancesForWorker(?, ?)}";  
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            
            stmt.setInt(1, idOuvrier);  
            stmt.registerOutParameter(2, OracleTypes.CURSOR); 
            
            
            stmt.execute();
            
            
            try (ResultSet rs = (ResultSet) stmt.getObject(2)) {  
                
                Map<Integer, Maintenance> maintenanceMap = new HashMap<>();
                
                while (rs.next()) {
                    int maintenanceId = rs.getInt("id_Maintenance");

                   
                    Maintenance maintenance = maintenanceMap.get(maintenanceId);
                    if (maintenance == null) {
                        maintenance = new Maintenance();
                        maintenance.setIdMaintenance(maintenanceId);
                        maintenance.setStatus(MaintenanceStatus.valueOf(rs.getString("MaintenanceStatus")));
                        maintenance.setDate(rs.getDate("DateMaitenance"));
                        maintenance.setRapport(rs.getString("Report"));
                        maintenance.setDuration(rs.getInt("Duration"));

                        Machine machine = new Machine();
                        machine.setId_machine(rs.getInt("id_Machine"));
                        machine.setStatus(OperatingStatus.valueOf(rs.getString("MachineStatus")));
                        machine.setTypeMachine(MachineType.valueOf(rs.getString("TypeMachine")));
                        machine.setZones(new ArrayList<>()); 
                        maintenance.setMachine(machine);

                        MaintenanceManager manager = new MaintenanceManager();
                        manager.setIdUser(rs.getInt("ManagerId"));
                        manager.setFirstName(rs.getString("ManagerFirstName"));
                        manager.setName(rs.getString("ManagerLastName"));
                        manager.setMatricule(rs.getString("ManagerMatricule"));
                        maintenance.setManager(manager);

                        maintenance.setWorkers(new ArrayList<>());

                       
                        Site site = new Site();
                        site.setIdSite(rs.getInt("id_site"));
                        site.setCity(rs.getString("SiteCity"));
                        machine.setSite(site); 

                        maintenanceMap.put(maintenanceId, maintenance);
                    }

                    
                    Machine machine = maintenance.getMachine();
                    int zoneId = rs.getInt("id_Zone");

                    
                    boolean zoneExists = machine.getZones().stream()
                        .anyMatch(zone -> zone.getIdZone() == zoneId);

                    if (!zoneExists) {
                        Zone zone = new Zone();
                        zone.setIdZone(zoneId);
                        zone.setCode(ColorCode.valueOf(rs.getString("Color_code")));
                        zone.setLetter(rs.getString("Letter"));
                        machine.getZones().add(zone); 
                    }

                    
                    Workers worker = new Workers();
                    worker.setIdUser(rs.getInt("WorkerId"));
                    worker.setFirstName(rs.getString("WorkerFirstName"));
                    worker.setName(rs.getString("WorkerLastName"));
                    worker.setMatricule(rs.getString("WorkerMatricule"));
                    maintenance.getWorkers().add(worker);
                }

                
                
                maintenances.addAll(maintenanceMap.values());
            }
        }
        return maintenances;
    }


    public boolean updateMaintenance(int idMaintenance, String rapport, int duration) {
        String sql = "{call UpdateMaintenance(?, ?, ?)}"; 

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

           
            stmt.setInt(1, idMaintenance);  
            stmt.setString(2, rapport);    
            stmt.setInt(3, duration);     

            
            stmt.execute();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    
    
    
    
    public List<Maintenance> getAllMaintenances() throws SQLException {
        List<Maintenance> maintenances = new ArrayList<>();
        String sql = "{call GetMachineMaintenanceDetails(?)}";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.registerOutParameter(1, OracleTypes.CURSOR);
            stmt.execute();

            try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                while (rs.next()) {
                    
                    Maintenance maintenance = new Maintenance();
                    maintenance.setIdMaintenance(rs.getInt("id_Maintenance"));
                    maintenance.setStatus(MaintenanceStatus.valueOf(rs.getString("MaintenanceStatus")));
                    maintenance.setDate(rs.getDate("DateMaitenance"));
                    maintenance.setRapport(rs.getString("Report"));
                    maintenance.setDuration(rs.getInt("Duration"));
                    
                    
                    Machine machine = new Machine();
                    machine.setId_machine(rs.getInt("id_Machine"));
                    machine.setStatus(OperatingStatus.valueOf(rs.getString("machine_status")));
                    machine.setTypeMachine(MachineType.valueOf(rs.getString("TypeMachine")));
                    
                    
                    MaintenanceManager responsable = new MaintenanceManager();
                    responsable.setIdUser(rs.getInt("responsable_id"));
                    responsable.setFirstName(rs.getString("responsable_firstname"));
                    responsable.setName(rs.getString("responsable_lastname"));
                    responsable.setMatricule(rs.getString("responsable_matricule"));
                    
                    
                    Zone zone = new Zone();
                    zone.setLetter(rs.getString("zone_letter"));
                    zone.setCode(ColorCode.valueOf(rs.getString("zone_color")));
                    
                    Site site = new Site();
                    site.setCity(rs.getString("site_city"));
                    
                    
                    List<Workers> ouvriersList = new ArrayList<>();
                    String ouvrierFirstName = rs.getString("ouvrier_firstname");
                    String ouvrierLastName = rs.getString("ouvrier_lastname");
                    String ouvrierMatricule = rs.getString("ouvrier_matricule");

                    if (ouvrierFirstName != null && ouvrierLastName != null) {
                        Workers worker = new Workers();
                        worker.setFirstName(ouvrierFirstName);
                        worker.setName(ouvrierLastName);
                        worker.setMatricule(ouvrierMatricule);
                        ouvriersList.add(worker);
                    }

                    
                    zone.setSite(site);
                    machine.setZones(new ArrayList<>());
                    machine.getZones().add(zone);  
                    maintenance.setMachine(machine);
                    maintenance.setManager(responsable);
                    maintenance.setWorkers(ouvriersList);
                    
                    maintenances.add(maintenance);
                }
            }
        }
        return maintenances;
    }
    
    
    public boolean addMaintenance(Date date, int machineId, List<Integer> workersIds, int managerId) throws Exception {
 	   Connection conn = null;
 	   CallableStatement stmt = null;
 	   ResultSet rs = null;
 	   int maintenanceId = 0;

 	   try {
 	       conn = DatabaseConnection.getInstance().getConnection();
 	       
 	       
 	       stmt = conn.prepareCall("{ call insert_maintenance(?, ?, ?, ?) }");
 	       stmt.setDate(1, new java.sql.Date(date.getTime()));
 	       stmt.setInt(2, machineId);
 	       stmt.setInt(3, managerId);
 	       stmt.registerOutParameter(4, Types.INTEGER); 
 	       
 	       stmt.execute();
 	       maintenanceId = stmt.getInt(4);
 	       
 	       
 	       stmt = conn.prepareCall("{ call insert_ouvrier_maintenance(?, ?) }");
 	       
 	       for(Integer workerId : workersIds) {
 	           stmt.setInt(1, workerId);
 	           stmt.setInt(2, maintenanceId);
 	           stmt.execute();
 	       }

 	       return true;

 	   } catch (SQLException e) {
 	       System.err.println("SQL Error: " + e.getMessage());
 	       throw new Exception("Error adding maintenance", e);
 	   } finally {
 	       if (rs != null) rs.close();
 	       if (stmt != null) stmt.close();
 	       if (conn != null) conn.close();
 	   }
 	}
 public List<Maintenance> GetMaintenanceByUserID(int userId) throws Exception {
     Connection conn = null;
     CallableStatement stmt = null;
     ResultSet rs = null;
     List<Maintenance> maintenances = new ArrayList<>();

     try {
         conn = DatabaseConnection.getInstance().getConnection();
         
         
         stmt = conn.prepareCall("{ call get_maintenances_by_user_id(?, ?) }");
         stmt.setInt(1, userId);
         stmt.registerOutParameter(2, OracleTypes.CURSOR); 

         
         stmt.execute();
         
         
         rs = (ResultSet) stmt.getObject(2);

         
         while (rs.next()) {
         	int maintenanceId = rs.getInt("id_Maintenance");
         	String maintenanceStatus = rs.getString("MaintenanceStatus");
         	java.sql.Date maintenanceDate = rs.getDate("DateMaitenance");
         	String report = rs.getString("Report");
         	int duration = rs.getInt("Duration");
         	int machineId = rs.getInt("id_Machine");
         	int userIdFromDb = rs.getInt("id_Users");

         	
         	Maintenance maintenance = new Maintenance(maintenanceId, maintenanceStatus, maintenanceDate, report, duration, machineId, userIdFromDb);
             maintenances.add(maintenance);
         }

         return maintenances;

     } catch (SQLException e) {
         System.err.println("SQL Error: " + e.getMessage());
         throw new Exception("Error retrieving maintenances", e);
     } finally {
         if (rs != null) rs.close();
         if (stmt != null) stmt.close();
         if (conn != null) conn.close();
     }
 }
 public boolean updateStatus(int maintenanceId, String status) throws Exception {
 	   Connection conn = null;
 	   CallableStatement stmt = null;
 	   ResultSet rs = null;

 	   try {
 	       conn = DatabaseConnection.getInstance().getConnection();
 	       stmt = conn.prepareCall("{ call update_maintenance_status(?, ?) }");
 	       stmt.setInt(1, maintenanceId);
 	       stmt.setString(2, status);
 	       stmt.execute();
 	       return true;

 	   } catch (SQLException e) {
 	       System.err.println("SQL Error: " + e.getMessage());
 	       throw new Exception("Error updating maintenance status", e);
 	   } finally {
 	       if (rs != null) rs.close();
 	       if (stmt != null) stmt.close();
 	       if (conn != null) conn.close();
 	   }
 	}





}
