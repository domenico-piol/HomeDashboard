package piol.name;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.sse.OutboundSseEvent;
import jakarta.ws.rs.sse.Sse;
import io.quarkus.qute.TemplateInstance;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.infrastructure.Infrastructure;

import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.jboss.resteasy.reactive.RestStreamElementType;

import com.pty4j.PtyProcess;
import com.pty4j.PtyProcessBuilder;

import io.quarkus.qute.Template;


@Path("/logs")
public class LogsResource {

    @Inject
    Template logs;

    @Inject
    Sse sse;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        String logsOutput = getLogs("HomeDashboard");
        return logs.data("ansible-logs", logsOutput);     
    }
    
    @GET
    @Path("{id}")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(String id) {
        String logsOutput = getLogs(id);
        return logs.data("ansible-logs", logsOutput);     
    }

    @GET
    @Path("/stream/{id}")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.TEXT_PLAIN)
    //public Multi<String> getStream(String id) {
    public Multi<OutboundSseEvent> getStream(String id) {
        String[] cmd = { "/bin/bash", "-c", "lancheck.sh" };
        
        Map<String, String> env = new HashMap<>(System.getenv());
        env.putIfAbsent("TERM", "xterm-256color");

        String logsOutput = "";

        try {
            PtyProcess process = new PtyProcessBuilder().setCommand(cmd).setEnvironment(env).setDirectory(System.getProperty("user.home")).start();

            return Multi.createFrom().<OutboundSseEvent>emitter(emitter -> {
                String line;

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    
                    while ((line = reader.readLine()) != null) {
                        // Stop reading if the browser tab is closed
                        if (emitter.isCancelled()) {
                            break;
                        }
                        emitter.emit(sse.newEvent(line + "\n"));
                    }
                    emitter.emit(sse.newEvent("DONE", "DONE")); // Send a custom 'done' event                    
                    emitter.complete();
                    System.out.println("Process completed");
                } catch (Exception e) {
                    emitter.fail(e);
                }
            }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
        
            //int exitCode = process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Multi.createFrom().item(sse.newEvent("\\n"));
    }


    private String getLogs(String id) {
        //String[] cmd = { "/bin/bash", "-c", "ls -lsa" };
        String[] cmd = { "/bin/bash", "-c", "ansible-playbook -version" };
        
        Map<String, String> env = new HashMap<>(System.getenv());
        env.putIfAbsent("TERM", "xterm-256color");

        String logsOutput = "";

        try {
            PtyProcess process = new PtyProcessBuilder().setCommand(cmd).setEnvironment(env).setDirectory(System.getProperty("user.home")).start();
          
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line = "";
                while ((line = reader.readLine()) != null) {
                    logsOutput += line + "\\n";
                }
            }
        
            int exitCode = process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return logsOutput.trim();
    }

    /*private String getLogStream(String id) {
        String[] cmd = { "/bin/bash", "-c", "lancheck.sh" };
        
        Map<String, String> env = new HashMap<>(System.getenv());
        env.putIfAbsent("TERM", "xterm-256color");

        String logsOutput = "";

        System.out.println("step 1.1 ");

        try {
            PtyProcess process = new PtyProcessBuilder().setCommand(cmd).setEnvironment(env).setDirectory(System.getProperty("user.home")).start();

            System.out.println("step 1.2 ");
          
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line = "";
                while ((line = reader.readLine()) != null) {
                    logsOutput += line + "\\n";

                    System.out.println("step 1.3 " + line);
                }
            }
        
            int exitCode = process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return logsOutput.trim();
    }*/
    
}
