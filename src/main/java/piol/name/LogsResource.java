package piol.name;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkus.qute.TemplateInstance;
import io.quarkus.qute.Template;


@Path("/logs")
public class LogsResource {

    @Inject
    Template logs;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        return logs.data("myname", "HomeDashboard");     
    }
    
    @GET
    @Path("{id}")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(String id) {
        return logs.data("myname", id);     
    }
    
}
