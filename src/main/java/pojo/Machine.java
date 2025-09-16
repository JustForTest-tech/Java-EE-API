package pojo;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonBackReference;

import dao.MachineDAO;
import dao.SiteDAO;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.servlet.ServletContext;

import enums.MachineType;
import enums.MaintenanceStatus;
import enums.OperatingStatus;


public class Machine implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6925743645000772497L;
	
	private int id_machine;
	private OperatingStatus status;
	private MachineType typeMachine;
	private Site site;
	private List<Zone> zones;
	private List<Maintenance> maintenances;
	private int idMaintenance;

	private ServletContext servletContext;
	
	
	public Machine() {
		super();
		// TODO Auto-gene rated constructor stub
		this.maintenances = new ArrayList<>();
	}
	public Machine(int idM,OperatingStatus status, MachineType typeMachine, Site site, List<Zone> zones,
			int id
			
			) throws Exception {
		super();
		this.id_machine = idM;
		this.status = status;
		this.typeMachine = typeMachine;
		this.site = site;
		this.zones = zones;
		this.maintenances = new ArrayList<>();
		this.idMaintenance=id;
		
	}
	
	public Machine(int machineId, OperatingStatus status2, MachineType type, Zone selectedZone, Site site2) {
	    this.id_machine = machineId;
	    this.status = status2;
	    this.typeMachine = type;
	    this.site = site2;
	    this.zones = new ArrayList<>(); 
	    this.zones.add(selectedZone);
	    this.maintenances = new ArrayList<>();
	}

	public Machine(int machineId, String status2, String typeMachine2) {
        this.id_machine = machineId;

        this.status = OperatingStatus.valueOf(status2);
        System.out.println("status"+status);
        this.typeMachine = MachineType.valueOf(typeMachine2);
        System.out.println("typeMachine"+typeMachine);
        this.zones = new ArrayList<>();
        this.maintenances = new ArrayList<>();
    }


	public void addMaintenance(Maintenance m) throws Exception {
    	if(m!=null && !maintenances.contains(m)) {
    		maintenances.add(m);
    	}else{
    		throw new Exception("error add maintenance");
    	}
    }


	public int getId_machine() {
		return id_machine;
	}


	public void setId_machine(int id_machine) {
		this.id_machine = id_machine;
	}


	public OperatingStatus getStatus() {
		return status;
	}


	public void setStatus(OperatingStatus operatingStatus) {
		this.status = operatingStatus;
	}


	
	public int getIdMaintenance() {
		return idMaintenance;
	}


	public void setIdMaintenance(int idMaintenance) {
		this.idMaintenance = idMaintenance;
	}


	public MachineType getTypeMachine() {
		return typeMachine;
	}


	public void setTypeMachine(MachineType typeMachine) {
		this.typeMachine = typeMachine;
	}


	public Site getSite() {
		return site;
	}


	public void setSite(Site site) {
		this.site = site;
	}


	public List<Zone> getZones() {
		return zones;
	}


	public void setZones(List<Zone> zones) {
		this.zones = zones;
	}


	public List<Maintenance> getMaintenances() {
		return maintenances;
	}


	public void setMaintenances(List<Maintenance> maintenances) {
		this.maintenances = maintenances;
	}
	
    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public ServletContext getServletContext() {
        return servletContext;
    }

    public static List<Machine> getAllMachines(ServletContext servletContext) throws Exception {
        MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
        return machineDAO.getAllMachinesWithDetails();
    }
	public static boolean deleteMachine(int machineId,ServletContext servletContext) throws Exception {
	    MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
	    return machineDAO.deleteMachine(machineId);
	}

	public static Machine addMachine(OperatingStatus status,MachineType type,Site site,Zone selectedZone,ServletContext servletContext) throws Exception {
		MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
		System.out.println("pojo machine");
        return machineDAO.addMachine(status, type, site,selectedZone); 
    }
	public static boolean modifyMachine(int machineId,String status,String type,int zoneId,ServletContext servletContext) throws Exception {
	    MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
	    return machineDAO.ModifyMachine( machineId, status, type, zoneId);
	}
	public static boolean associerMachine(int machineId,int zoneId,ServletContext servletContext) throws Exception {
	    MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
	    return machineDAO.associerMachine(machineId, zoneId);
	}
	public static List<Machine> MachineZone(ServletContext servletContext) throws Exception {
        MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
        return machineDAO.MachineZone();
    }
	public static List<Machine> getMachinesMaintenances(ServletContext servletContext) throws Exception {
        MachineDAO machineDAO = MachineDAO.getInstance(servletContext);
        return machineDAO.getAllMachinesMaintenances();
    }

	@Override
	public String toString() {
		return "Machine [status=" + status + ", typeMachine=" + typeMachine + ", site=" + site + ", zones=" + zones
				+ ", maintenances=" + maintenances + "]";
	}


	@Override
	public int hashCode() {
		return Objects.hash(idMaintenance, maintenances, site, status, typeMachine, zones);
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Machine other = (Machine) obj;
		return idMaintenance == other.idMaintenance && Objects.equals(maintenances, other.maintenances)
				&& Objects.equals(site, other.site) && status == other.status && typeMachine == other.typeMachine
				&& Objects.equals(zones, other.zones);
	}
	
	
}
