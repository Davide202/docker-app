package it.davidone.docker_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateContainerRequest {
    private String image;
    private String name;
    private String command;
    private List<String> envVars;
    private List<String> ports;
    private List<String> volumes;
    private String restartPolicy;
    private boolean startOnCreate;
}
