package API;

import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletContext;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import pojo.Maintenance;
import pojo.Users;

@Path("/user")
public class UserAPI {
    @Context
    private ServletContext servletContext;

    @GET
    @Path("/validate")
    @Produces(MediaType.APPLICATION_JSON)
    public Response validateUser(@QueryParam("matricule") String matricule, @QueryParam("password") String password) {
        try {
            int isValid = Users.validateUser(servletContext, matricule, password);

            
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode jsonResponse = mapper.createObjectNode();
            jsonResponse.put("userType", isValid);

            return Response.ok(jsonResponse).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Erreur lors de la validation de l'utilisateur.")
                .build();
        }
    }
    
    @GET
    @Path("/user/{type}/{mat}") 
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserByMatricule(@PathParam("type") int idUser,@PathParam("mat") String matricule) throws SQLException {
        try {
            
            int id = Users.getUserByMatricule(servletContext,idUser,matricule);
            
            
            return Response.status(Status.OK)
                    .entity(id)
                    .build();
        } catch (Exception e) {
            
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur inattendue lors de la récupération des id pour les users.")
                    .build();
        }
    }
    

}

    
