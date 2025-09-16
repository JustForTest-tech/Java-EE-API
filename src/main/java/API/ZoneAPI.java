package API;

import java.util.List;


import javax.servlet.ServletContext;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import dao.ZoneDAO;
import pojo.Zone;

@Path("/zones")
public class ZoneAPI {
	@Context
    private ServletContext servletContext;
	
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllZones() {
        try {
        	System.out.println("ZONE API");
        	List<Zone> zones = ZoneDAO.getInstance(servletContext).getAllZonesWithSites();
        	return Response.status(Status.OK)
        	        .entity(zones)
        	        .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erreur lors de la récupération du site").build();
        }
    }
    
}