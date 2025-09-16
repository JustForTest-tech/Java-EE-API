package API;

import java.sql.SQLException;






import java.util.List;

import javax.servlet.ServletContext;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import dao.WorkersDAO;
import pojo.Workers;



@Path("/workers")
public class WorkersAPI {
    @Context
    private ServletContext servletContext;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllWorkers() {
        try {
            List<Workers> workers = WorkersDAO.getInstance(servletContext).getWorkers();
            return Response.status(Status.OK)
                    .entity(workers)
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Status.INTERNAL_SERVER_ERROR)
                    .entity("Une erreur est survenue lors de la récupération des ouvriers : " + e.getMessage())
                    .build();
        }
    }
}
