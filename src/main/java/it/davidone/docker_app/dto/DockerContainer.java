package it.davidone.docker_app.dto;

import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.ContainerPort;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DockerContainer {
    private String id;
    private List<String> name;
    private String image;
    private String status;
    private List<String> ports;



    public static DockerContainer build(Container container){
        DockerContainer dockerContainer = new DockerContainer();
        dockerContainer.setId(container.getId());
        dockerContainer.setName(List.of(container.getNames()));
        dockerContainer.setImage(container.getImage());
        dockerContainer.setStatus(container.getStatus());
        dockerContainer.setPorts(new ArrayList<>());
        ContainerPort[] containerPorts = container.getPorts();
        for (ContainerPort containerPort : containerPorts) {
            dockerContainer.getPorts().add(
              " [Priv " + containerPort.getPrivatePort() +
              " - Pub " +  containerPort.getPublicPort() + "] "
            );
        }
        return dockerContainer;
    }
}
