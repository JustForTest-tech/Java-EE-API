package API;

import java.util.List;


import javax.servlet.ServletContext;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import dao.MachineDAO;
import dao.SiteDAO;
import enums.MachineType;
import enums.MaintenanceStatus;
import pojo.Machine;
import pojo.Site;
import pojo.Zone;

@Path("/machines")
public class MachineAPI {
	@Context
    private ServletContext servletContext;
	
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMachine() {
        try {
        	List<Machine> Machines = Machine.getAllMachines(servletContext);
        	return Response.status(Status.OK)
        	        .entity(Machines)
        	        .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erreur lors de la récupération du site").build();
        }
    }
    
    @DELETE
    @Path("/deleteMachine")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteMachine(@Context ServletContext servletContext, @QueryParam("machineId") int machineId) {
        try {
            boolean isDeleted = Machine.deleteMachine(machineId,servletContext);
            
            if (isDeleted) {
                return Response.status(Status.OK)
                    .entity(true)
                    .build();
            } else {
                return Response.status(Status.NOT_FOUND)
                    .entity("La machine avec l'ID " + machineId + " n'a pas été trouvée.")
                    .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Erreur lors de la suppression de la machine : " + e.getMessage())
                .build();
        }
    }
    @POST
    @Path("/addMachine")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addMachine(Machine machineRequest) {
        try {
        	 
            System.out.println("!Status de la machine: " + machineRequest.getStatus());
            System.out.println("Type de la machine: " + machineRequest.getTypeMachine());
            
            if (machineRequest.getZones() != null && !machineRequest.getZones().isEmpty()) {
                Zone selectedZone = machineRequest.getZones().get(0);
                System.out.println("Zone ID: " + selectedZone.getIdZone());
                if (selectedZone.getSite() != null) {
                    System.out.println("Site ID: " + selectedZone.getSite().getIdSite());
                    System.out.println("Site City: " + selectedZone.getSite().getCity());
                } else {
                    System.out.println("Aucun site associé à cette zone.");
                }
            } else {
                System.out.println("Aucune zone associée à la machine.");
            }

            if (machineRequest == null || machineRequest.getZones() == null || machineRequest.getZones().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Les informations de la machine ou des zones sont manquantes.")
                    .build();
            }

            
            Zone selectedZone = machineRequest.getZones().get(0);

            
            if (selectedZone.getSite() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Le site associé à la zone est manquant.")
                    .build();
            }

            Machine addedMachine = Machine.addMachine(machineRequest.getStatus()
            		, machineRequest.getTypeMachine(), 
            		selectedZone.getSite(), selectedZone, servletContext);

            
            return Response.status(Response.Status.CREATED)
                .entity(addedMachine)
                .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Erreur lors de l'ajout de la machine : " + e.getMessage())
                .build();
        }
    }
    
    @PUT
    @Path("/modifyMachine")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response modifyMachine(@Context ServletContext servletContext, @QueryParam("machineId") int machineId,
                                @QueryParam("status") String status, @QueryParam("type") String type,
                                @QueryParam("zoneId") int zoneId) {
        try {
        	System.out.println("----------------------------------------------------");
        	System.out.println("Dans modify machine de machineAPI");
        	System.out.println(" Machine id : " + machineId + " status : " + status + " type : " + type + 
        			" zoneId : " + zoneId);
        	System.out.println("----------------------------------------------------");
            boolean isModified = Machine.modifyMachine(machineId, status, type, zoneId, servletContext);

            if (isModified) {
                return Response.status(Status.OK)
                        .entity(true)
                        .build();
            } else {
                return Response.status(Status.NOT_FOUND)
                        .entity("La machine avec l'ID " + machineId + " n'a pas été trouvée.")
                        .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur lors de la modification de la machine : " + e.getMessage())
                    .build();
        }
    }
    @PUT
    @Path("/associerMachine")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response associerMachine(@Context ServletContext servletContext, 
                                    @FormParam("machineId") int machineId, 
                                    @FormParam("zoneId") int zoneId) {
        try {
            
            System.out.println("Dans associerMachine de l'API : Machine ID = " + machineId + ", Zone ID = " + zoneId);

            
            boolean isAssociated = Machine.associerMachine(machineId, zoneId,servletContext);

            if (isAssociated) {
                return Response.status(Status.OK)
                        .entity(true)  
                        .build();
            } else {
                return Response.status(Status.BAD_REQUEST)
                        .entity("Impossible d'associer la machine avec l'ID " + machineId + " à la zone avec l'ID " + zoneId)
                        .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur lors de l'association de la machine à la zone : " + e.getMessage())
                    .build();
        }
    }
    @GET
    @Path("/machineZone")
    @Produces(MediaType.APPLICATION_JSON)
    public Response machineZone(@Context ServletContext servletContext) {
        try {
            List<Machine> machines = Machine.MachineZone(servletContext);
            
            return Response.status(Status.OK)
                .entity(machines)
                .build();
                
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Status.INTERNAL_SERVER_ERROR)
                .entity("Erreur lors de la récupération des machines : " + e.getMessage())
                .build();
        }
    }
    
    @GET
    @Path("/machinesMaintenances")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMachinesMaintenances() {
        try {
        	List<Machine> Machines = Machine.getMachinesMaintenances(servletContext);
        	return Response.status(Status.OK)
        	        .entity(Machines)
        	        .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erreur lors de la récupération du maintenaces des machines").build();
        }
    }
}
