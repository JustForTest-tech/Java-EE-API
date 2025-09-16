package dao;

import java.sql.*;


import java.util.*;

import javax.servlet.ServletContext;

import oracle.jdbc.OracleTypes;
import pojo.*;
import singleton.DatabaseConnection;
import enums.*;

public class MachineDAO {
	
	private static MachineDAO instance;
	private ServletContext servletContext;

	public MachineDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public static MachineDAO getInstance(ServletContext servletContext) {
        if (instance == null) {
            instance = new MachineDAO(servletContext);
        }
        return instance;
    }
    public List<Machine> getAllMachinesWithDetails() throws Exception {
        Map<Integer, Machine> machineMap = new HashMap<>();
        
        String sql = "{call GetAllMachinesWithDetails(?)}";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            stmt.registerOutParameter(1, OracleTypes.CURSOR);
            stmt.execute();
            
            ResultSet rs = (ResultSet) stmt.getObject(1);
            
            while (rs.next()) {
                int machineId = rs.getInt("id_Machine");
                
                
                Machine machine = machineMap.computeIfAbsent(machineId, k -> {
                    try {
                        Machine m = new Machine();
                        m.setId_machine(machineId);
                        m.setIdMaintenance(machineId);
                        m.setStatus(OperatingStatus.valueOf(rs.getString("status")));
                        m.setTypeMachine(MachineType.valueOf(rs.getString("TypeMachine")));
                        return m;
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
                
                
                int maintenanceId = rs.getInt("id_Maintenance");
                if (!rs.wasNull()) {
                    Maintenance maintenance = new Maintenance();
                    maintenance.setIdMaintenance(maintenanceId);
                    maintenance.setStatus(MaintenanceStatus.valueOf(rs.getString("MaintenanceStatus")));
                    maintenance.setDate(rs.getDate("DateMaitenance"));
                    maintenance.setRapport(rs.getString("Report"));
                    maintenance.setDuration(rs.getInt("Duration"));
                    
                    
                    MaintenanceManager responsable = new MaintenanceManager();
                    responsable.setIdUser(rs.getInt("id_Users"));
                    responsable.setFirstName(rs.getString("FirstName"));
                    responsable.setName(rs.getString("LastName"));
                    responsable.setMatricule(rs.getString("Matricule"));
                    
                    maintenance.setManager(responsable);
                    
                    try {
                        machine.addMaintenance(maintenance);
                    } catch (Exception e) {
                        
                        System.err.println("Erreur lors de l'ajout de la maintenance : " + e.getMessage());
                    }
                }
            }
        }
        
        return new ArrayList<>(machineMap.values());
    }
    public Machine addMachine(OperatingStatus status, MachineType type,Site site, Zone selectedZone) throws Exception {
    	Connection conn = null;
    	CallableStatement stmt = null;
        int machineId = -1;
        System.out.println("&");

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareCall("{ call add_machine(?, ?, ?, ?) }");
            System.out.println("Connexion et préparation de l'appel à la procédure réussies.");

            
            stmt.setString(1, status.toString());
            stmt.setString(2, type.toString());
            stmt.setInt(3, selectedZone.getIdZone());
            System.out.println("Paramètres d'entrée définis : " + status + ", " + type + ", " + selectedZone.getIdZone());

            
            stmt.registerOutParameter(4, Types.INTEGER);
            System.out.println("Paramètre de sortie enregistré.");

            stmt.execute();
            System.out.println("Procédure exécutée avec succès.");

            
            machineId = stmt.getInt(4);
            System.out.println("ID de la machine générée : " + machineId);

            
            Machine ma = new Machine(machineId, status, type, selectedZone, site);
            System.out.println("Objet Machine créé : " + ma.toString());

            return ma;

        } catch (SQLException e) {
            System.err.println("Code d'erreur SQL : " + e.getErrorCode());
            System.err.println("État SQL : " + e.getSQLState());
            System.err.println("Message : " + e.getMessage());
            throw new Exception("Erreur lors de l'ajout de la machine", e);
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    public boolean deleteMachine(int machineId) throws Exception {
        Connection conn = null;
        CallableStatement stmt = null;
        boolean success = false;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareCall("{ call delete_machine(?, ?) }");
            System.out.println("Connexion et préparation de l'appel à la procédure réussies.");

            
            stmt.setInt(1, machineId);
            System.out.println("ID de la machine à supprimer : " + machineId);

            
            stmt.registerOutParameter(2, Types.INTEGER);
            System.out.println("Paramètre de sortie enregistré.");

            stmt.execute();
            System.out.println("Procédure exécutée.");

            
            success = (stmt.getInt(2) == 1);
            System.out.println("Résultat de la suppression : " + (success ? "réussi" : "échoué"));

            return success;

        } catch (SQLException e) {
            System.err.println("Code d'erreur SQL : " + e.getErrorCode());
            System.err.println("État SQL : " + e.getSQLState());
            System.err.println("Message : " + e.getMessage());
            throw new Exception("Erreur lors de la suppression de la machine", e);
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    
    public boolean ModifyMachine(int machineId, String status, String type, int zoneId) throws Exception {
        Connection conn = null;
        CallableStatement stmt = null;
        boolean success = false;

        try {
        	System.out.println(" Machine id : " + machineId + " status : " + status + " type : " + type + 
        			" zoneId : " + zoneId);
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareCall("{call ModifyMachine(?,?,?,?,?)}");
            
            stmt.setInt(1, machineId);
            stmt.setString(2, status);
            stmt.setString(3, type);
            stmt.setInt(4, zoneId);
            stmt.registerOutParameter(5, Types.BOOLEAN);
            
            stmt.execute();
            success = stmt.getBoolean(5);
            
            return success;

        } catch (SQLException e) {
            System.err.println("Code d'erreur SQL : " + e.getErrorCode());
            System.err.println("État SQL : " + e.getSQLState());
            System.err.println("Message : " + e.getMessage());
            throw new Exception("Erreur lors de la modification de la machine", e);
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    public boolean associerMachine(int machineId, int zoneId) throws Exception {
        Connection conn = null;
        CallableStatement stmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareCall("{ call associer_machine_zone(?, ?, ?) }");

            stmt.setInt(1, machineId);
            stmt.setInt(2, zoneId);
            stmt.registerOutParameter(3, Types.INTEGER);

            stmt.execute();

            int result = stmt.getInt(3);

            switch (result) {
                case 1:
                    System.out.println("Association réussie.");
                    return true;
                case -1:
                    System.out.println("L'association existe déjà.");
                    return false;
                default:
                    System.err.println("Erreur inconnue lors de l'association.");
                    return false;
            }

        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    public List<Machine> MachineZone() throws Exception {
    	System.out.println("Dans machine zone de machine dao");
        Map<Integer, Machine> machineMap = new HashMap<>();
        Map<Integer, List<Zone>> machineZonesMap = new HashMap<>();  // Pour stocker les zones de chaque machine

        String sql = "{call GET_ZONE_MACHINES(?)}";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.registerOutParameter(1, OracleTypes.CURSOR);
            stmt.execute();

            ResultSet rs = (ResultSet) stmt.getObject(1);

            while (rs.next()) {
                int machineId = rs.getInt("id_Machine");

                
                Machine machine = machineMap.computeIfAbsent(machineId, k -> {
                    try {
                        Machine m = new Machine();
                        m.setId_machine(machineId);
                        return m;
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

               
                List<Zone> zoneList = machineZonesMap.computeIfAbsent(machineId, k -> new ArrayList<>());

                
                Zone zone = new Zone();
                zone.setIdZone(rs.getInt("id_Zone"));
                zone.setLetter(rs.getString("Letter"));
                zoneList.add(zone);
                
                
                machine.setZones(zoneList);
                
            }
        }
        System.out.println("Dans DAO : ");
        for (Machine machine : machineMap.values()) {
            System.out.println("Machine ID: " + machine.getId_machine());
            if (machine.getZones() != null && !machine.getZones().isEmpty()) {
                for (Zone zone : machine.getZones()) {
                    System.out.println("    Zone ID: " + zone.getIdZone());
                }
            } else {
                System.out.println("    Aucune zone associée.");
            }
        }

        return new ArrayList<>(machineMap.values());
    }
    
    public List<Machine> getAllMachinesMaintenances() throws SQLException {
        List<Machine> machines = new ArrayList<>();
        String sql = "{call GetMachineMaintenanceDetails(?)}";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.registerOutParameter(1, OracleTypes.CURSOR);
            stmt.execute();

            try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                while (rs.next()) {
                    
                    Machine machine = new Machine();
                    machine.setId_machine(rs.getInt("id_Machine"));
                    machine.setStatus(OperatingStatus.valueOf(rs.getString("machine_status")));
                    machine.setTypeMachine(MachineType.valueOf(rs.getString("TypeMachine")));

                    
                    String zonesInfo = rs.getString("zones_info");
                    List<Zone> zones = new ArrayList<>();
                    if (zonesInfo != null && !zonesInfo.isEmpty()) {
                        String[] zoneEntries = zonesInfo.split(" \\| ");
                        for (String zoneEntry : zoneEntries) {
                            
                            String[] parts = zoneEntry.split(", Site: ");
                            String zoneDetails = parts[0];
                            String city = parts[1];

                            Zone zone = new Zone();
                            zone.setLetter(zoneDetails.substring(0, 1));
                            zone.setCode(ColorCode.valueOf(
                                zoneDetails.substring(zoneDetails.indexOf('(') + 1, 
                                                   zoneDetails.indexOf(')'))));

                            Site site = new Site();
                            site.setCity(city);
                            zone.setSite(site);
                            zones.add(zone);
                        }
                    }
                    machine.setZones(zones);

                    
                    int maintenanceId = rs.getInt("id_Maintenance");
                    if (!rs.wasNull()) {
                        Maintenance maintenance = new Maintenance();
                        maintenance.setIdMaintenance(maintenanceId);

                        String maintenanceStatusStr = rs.getString("MaintenanceStatus");
                        if (maintenanceStatusStr != null) {
                            maintenance.setStatus(MaintenanceStatus.valueOf(maintenanceStatusStr));
                        }

                        maintenance.setDate(rs.getDate("DateMaitenance"));
                        maintenance.setRapport(rs.getString("Report"));
                        maintenance.setDuration(rs.getInt("Duration"));

                        
                        MaintenanceManager manager = new MaintenanceManager();
                        manager.setIdUser(rs.getInt("resp_id"));
                        manager.setFirstName(rs.getString("resp_firstname"));
                        manager.setName(rs.getString("resp_lastname"));
                        manager.setMatricule(rs.getString("resp_matricule"));
                        maintenance.setManager(manager);

                        
                        List<Workers> ouvriersList = new ArrayList<>();
                        String ouvriersStr = rs.getString("ouvriers");
                        if (ouvriersStr != null && !ouvriersStr.isEmpty()) {
                            String[] ouvriersArray = ouvriersStr.split(", ");
                            for (String ouvrier : ouvriersArray) {
                                Workers worker = new Workers();
                                String[] workerDetails = ouvrier.split(" \\(");
                                String[] names = workerDetails[0].split(" ");
                                worker.setFirstName(names[0]);
                                worker.setName(names[1]);
                                worker.setMatricule(workerDetails[1].replace(")", ""));
                                ouvriersList.add(worker);
                            }
                        }
                        maintenance.setWorkers(ouvriersList);

                        machine.setMaintenances(new ArrayList<>());
                        machine.getMaintenances().add(maintenance);
                    }

                    machines.add(machine);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la récupération des machines et maintenances.", e);
        }
        return machines;
    }
    
    /*public List<Machine> getAllMachinesMaintenances() throws SQLException {
        List<Machine> machines = new ArrayList<>();
        String sql = "{call GetMachineMaintenanceDetails(?)}";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.registerOutParameter(1, OracleTypes.CURSOR);
            stmt.execute();

            try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                while (rs.next()) {
                    
                    Machine machine = new Machine();
                    machine.setId_machine(rs.getInt("id_Machine"));
                    machine.setStatus(OperatingStatus.valueOf(rs.getString("machine_status")));
                    machine.setTypeMachine(MachineType.valueOf(rs.getString("TypeMachine")));

                    
                    Zone zone = new Zone();
                    zone.setIdZone(rs.getInt("id_Zone"));
                    zone.setLetter(rs.getString("Letter"));
                    zone.setCode(ColorCode.valueOf(rs.getString("Color_code")));

                    
                    Site site = new Site();
                    site.setIdSite(rs.getInt("id_site"));
                    site.setCity(rs.getString("City"));

                    
                    zone.setSite(site);

                    
                    List<Zone> zones = new ArrayList<>();
                    zones.add(zone);
                    machine.setZones(zones);

                    
                    int maintenanceId = rs.getInt("id_Maintenance");
                    if (!rs.wasNull()) { 
                        Maintenance maintenance = new Maintenance();
                        maintenance.setIdMaintenance(maintenanceId);

                        String maintenanceStatusStr = rs.getString("MaintenanceStatus");
                        if (maintenanceStatusStr != null) {
                            maintenance.setStatus(MaintenanceStatus.valueOf(maintenanceStatusStr));
                        } else {
                            System.out.println("MaintenanceStatus est null pour l'ID Maintenance : " + maintenanceId);
                        }

                        maintenance.setDate(rs.getDate("DateMaitenance"));
                        maintenance.setRapport(rs.getString("Report"));
                        maintenance.setDuration(rs.getInt("Duration"));

                        
                        MaintenanceManager manager = new MaintenanceManager();
                        manager.setIdUser(rs.getInt("resp_id"));
                        manager.setFirstName(rs.getString("resp_firstname"));
                        manager.setName(rs.getString("resp_lastname"));
                        manager.setMatricule(rs.getString("resp_matricule"));
                        maintenance.setManager(manager);

                        
                        List<Workers> ouvriersList = new ArrayList<>();
                        String ouvriersStr = rs.getString("ouvriers");

                        if (ouvriersStr != null && !ouvriersStr.isEmpty()) {
                            String[] ouvriersArray = ouvriersStr.split(", ");
                            for (String ouvrier : ouvriersArray) {
                                Workers worker = new Workers();
                                String[] workerDetails = ouvrier.split(" \\(");
                                worker.setFirstName(workerDetails[0].split(" ")[0]);
                                worker.setName(workerDetails[0].split(" ")[1]);
                                worker.setMatricule(workerDetails[1].replace(")", ""));
                                ouvriersList.add(worker);
                            }
                        }
                        maintenance.setWorkers(ouvriersList);

                        
                        machine.setMaintenances(new ArrayList<>());
                        machine.getMaintenances().add(maintenance);
                    } else {
                        System.out.println("Pas de maintenance pour la machine ID : " + machine.getId_machine());
                    }

                    
                    machines.add(machine);
                    System.out.println("Machine ajoutée : ID = " + machine.getId_machine());
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la récupération des machines et maintenances.", e);
        }
        return machines;
    }*/

}