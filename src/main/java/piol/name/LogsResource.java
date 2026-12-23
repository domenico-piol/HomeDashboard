package piol.name;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkus.qute.TemplateInstance;

import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


import com.pty4j.PtyProcess;
import com.pty4j.PtyProcessBuilder;

import io.quarkus.qute.Template;


@Path("/logs")
public class LogsResource {

    @Inject
    Template logs;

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
    
}
