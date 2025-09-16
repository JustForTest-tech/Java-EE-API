package API;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.servlet.ServletContext;
import javax.ws.rs.Consumes;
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

import dao.MaintenanceDAO;
import pojo.Maintenance;

@Path("/maintenances")
public class MaintenanceAPI {
	@Context
    private ServletContext servletContext;

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAllMaintenances() throws SQLException {
	    try {
	        
	        List<Maintenance> maintenances = MaintenanceDAO.getInstance(servletContext).getAllMaintenances();
	        
	        
	        return Response.status(Status.OK)
	                .entity(maintenances)
	                .build();
	    } catch (Exception e) {
	        
	        e.printStackTrace();
	        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
	                .entity("Erreur inattendue lors de la récupération des maintenances.")
	                .build();
	    }
	}
	
	@GET
    @Path("/worker/{id}") 
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMaintenancesByWorker(@PathParam("id") int idOuvrier) throws SQLException {
        try {
            
            List<Maintenance> maintenances = Maintenance.getMaintenancesForWorker(idOuvrier,servletContext);
            
            
            return Response.status(Status.OK)
                    .entity(maintenances)
                    .build();
        } catch (Exception e) {
            
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur inattendue lors de la récupération des maintenances pour l'ouvrier.")
                    .build();
        }
    }
	
	
	@PUT
	@Path("/update")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateMaintenance(
	        @QueryParam("id") int idMaintenance,
	        @QueryParam("rapport") String rapport,
	        @QueryParam("duration") int duration) {
	    try {
	    	System.out.println("salut ic dans maintena api");
	        
	        if (idMaintenance <= 0 || rapport == null || rapport.isEmpty() || duration <= 0) {
	            return Response.status(Status.BAD_REQUEST)
	                    .entity("Paramètres invalides pour la mise à jour de la maintenance.")
	                    .build();
	        }

	        Maintenance m = new Maintenance();
	        m.setIdMaintenance(idMaintenance);
	        
	        
	        boolean success=m.updateMaintenance(rapport, duration, servletContext);
	        
	        //MaintenanceDAO maintenanceDAO = MaintenanceDAO.getInstance(servletContext);
	        //boolean success = maintenanceDAO.updateMaintenance(idMaintenance, rapport, duration);

	        System.out.println("success api 2 : "+success);
	        if (success) {
	            return Response.status(Status.OK)
	                    .entity(true)
	                    .build();
	        	
	        } else {
	            return Response.status(Status.NOT_FOUND)
	                    .entity("Maintenance introuvable avec l'ID spécifié.")
	                    .build();
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
	                .entity("Erreur inattendue lors de la mise à jour de la maintenance.")
	                .build();
	    }
	}
	@POST
	@Path("/addMaintenance")
	@Produces(MediaType.APPLICATION_JSON)
	public Response addMaintenance(@Context ServletContext servletContext, 
	                                @QueryParam("machineId") int machineId,
	                                @QueryParam("date") String dateString,
	                                @QueryParam("workerId") List<Integer> workersIds,
	                                @QueryParam("managerId") int managerId) { 
	    System.out.println("On est dans maintenanceAPI");
	    try {
	        
	        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	        java.util.Date utilDate = sdf.parse(dateString);

	        
	        java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
	        
	        
	        System.out.println("Machine ID : " + machineId);
	        System.out.println("Date : " + dateString);
	        System.out.println("Liste des workers : " + workersIds);
	        System.out.println("Manager ID : " + managerId);

	        
	        boolean isAdded = Maintenance.addMaintenance(servletContext, sqlDate, machineId, workersIds, managerId);

	        if (isAdded) {
	            return Response.status(Status.OK)
	                .entity(true)
	                .build();
	        } else {
	            return Response.status(Status.NOT_FOUND)
	                .entity("La machine avec l'ID " + machineId + " n'a pas été trouvée.")
	                .build();
	        }
	    } catch (ParseException e) {
	        e.printStackTrace();
	        return Response.status(Response.Status.BAD_REQUEST)
	            .entity("Format de date invalide.")
	            .build();
	    } catch (Exception e) {
	        e.printStackTrace();
	        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
	            .entity("Erreur lors de l'ajout de la maintenance : " + e.getMessage())
	            .build();
	    }
	}

	@GET
	@Path("/getMaintenanceByUserID")
	@Produces(MediaType.APPLICATION_JSON)
	public Response GetMaintenanceByUserID(@Context ServletContext servletContext, 
	                                        @QueryParam("userId") int userId) {
	    System.out.println("On est dans maintenanceAPI getMaintenanceByUserID");

	    try {
	        
	        System.out.println("User ID : " + userId);

	        
	        List<Maintenance> maintenances = Maintenance.GetMaintenanceByUserID(servletContext,userId);

	        
	        if (maintenances != null && !maintenances.isEmpty()) {
	            
	            return Response.status(Status.OK)
	                .entity(maintenances)
	                .build();
	        } else {
	            return Response.status(Status.NOT_FOUND)
	                .entity("Aucune maintenance trouvée pour cet utilisateur.")
	                .build();
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
	            .entity("Erreur lors de la récupération des maintenances : " + e.getMessage())
	            .build();
	    }
	}

	@POST
	@Path("/updateStatus")
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateMaintenanceStatus(@Context ServletContext servletContext,
											@QueryParam("maintenanceId") int maintenanceId, 
	                                         @QueryParam("status") String status) {
	    System.out.println("On est dans updateStatus de MaintenanceAPI");
	    try {
	        
	        System.out.println("Maintenance ID : " + maintenanceId);
	        System.out.println("Nouveau statut : " + status);

	        
	        boolean isUpdated = Maintenance.updateStatus(servletContext,maintenanceId, status);

	        if (isUpdated) {
	            return Response.status(Status.OK)
	                .entity(true)
	                .build();
	        } else {
	            return Response.status(Status.NOT_FOUND)
	                .entity("La maintenance avec l'ID " + maintenanceId + " n'a pas été trouvée ou n'a pas pu être mise à jour.")
	                .build();
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
	            .entity("Erreur lors de la mise à jour de la maintenance : " + e.getMessage())
	            .build();
	    }
	}
 
  
	
}
