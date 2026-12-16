package it.davidone.docker_app.dto;

import com.github.dockerjava.api.command.InspectVolumeResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DockerVolume {


    private String name;
    private String driver;
    private String mountpoint;
    private String created;

    public static DockerVolume build(
            InspectVolumeResponse v
    ){
        DockerVolume dockerVolume = new DockerVolume();

        dockerVolume.setName(v.getName());
        dockerVolume.setDriver(v.getDriver());
        dockerVolume.setMountpoint(v.getMountpoint());
        return dockerVolume;
    }
}
