package API;

import javax.servlet.ServletContext;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import dao.SiteDAO;
import pojo.Site;

@Path("/site")
public class SiteAPI {
	@Context
    private ServletContext servletContext;
	
    @GET
    @Path("/SiteByUserType/{userType}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSiteByUserType(@PathParam("userType") int userType) {
        try {
            Site site = Site.getSiteCity(servletContext, userType);
            return Response.status(Status.OK)
                    .entity(site)
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur lors de la récupération du site")
                    .build();
        }
    }
}
