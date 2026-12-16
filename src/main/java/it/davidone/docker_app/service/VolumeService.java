package it.davidone.docker_app.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.ListVolumesCmd;
import com.github.dockerjava.api.command.ListVolumesResponse;
import com.github.dockerjava.api.model.Volume;
import it.davidone.docker_app.dto.DockerVolume;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VolumeService {

    private final DockerClient dockerClient;

    public List<DockerVolume> getVolumes() {
        ListVolumesCmd cmd = dockerClient.listVolumesCmd();
        ListVolumesResponse volumes = cmd.exec();
        return volumes.getVolumes().stream().map(DockerVolume::build).toList();
    }

    public void delete(String s) {
        dockerClient.removeVolumeCmd(s).exec();
    }
}
