package it.davidone.docker_app.service;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.ListContainersCmd;
import com.github.dockerjava.api.command.LogContainerCmd;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.Volume;
import it.davidone.docker_app.dto.DockerContainer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import com.github.dockerjava.api.command.CreateContainerCmd;
import it.davidone.docker_app.dto.CreateContainerRequest;
import com.github.dockerjava.api.command.CreateContainerCmd;
import it.davidone.docker_app.dto.CreateContainerRequest;

@Service
@RequiredArgsConstructor
public class ContainerService {
    private final DockerClient dockerClient;
    public List<DockerContainer> getContainers(Collection<String> id) {
        ListContainersCmd cmd = dockerClient.listContainersCmd();
        cmd = cmd.withShowAll(true);
        if (id != null && !id.isEmpty()){
            cmd = cmd.withIdFilter(id);
        }
        List<Container> containers = cmd.exec();
        return containers.stream().map(DockerContainer::build).toList();
    }
    public void removeContainer(String containerId) {
        dockerClient.removeContainerCmd(containerId).exec();
    }
    public void startContainer(String containerId) {
        dockerClient.startContainerCmd(containerId).exec();
    }
    public void stopContainer(String containerId) {
        dockerClient.stopContainerCmd(containerId).exec();
    }
    public void restartContainer(String containerId) {
        dockerClient.restartContainerCmd(containerId).exec();
    }
    public DockerContainer getContainer(String containerId) {
        return getContainers(Collections.singleton(containerId)).stream().findFirst().orElse(null);
    }
    public List<String> getLogs(DockerContainer dc, int tail) {
        if (dc == null || dc.getId() == null) {
            return List.of();
        }
        List<String> logs = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        LogContainerCmd cmd = dockerClient.logContainerCmd(dc.getId()).withStdOut(true).withStdErr(true).withTail(tail);
        try {
            ResultCallback<Frame> callback = cmd.exec(new ResultCallback.Adapter<Frame>() {
                @Override
                public void onNext(Frame frame) {
                    if (frame != null && frame.getPayload() != null) {
                        String line = new String(frame.getPayload(), StandardCharsets.UTF_8).replaceAll("\\R$", "");
                        logs.add(line);
                    }
                }
                @Override
                public void onError(Throwable throwable) {
                    logs.add("[ERROR reading logs] " + throwable.getMessage());
                    latch.countDown();
                }
                @Override
                public void onComplete() {
                    latch.countDown();
                }
            });
            boolean completed = latch.await(10, TimeUnit.SECONDS);
            if (!completed) {
                callback.close();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logs.add("[INTERRUPTED] " + e.getMessage());
        } catch (Exception e) {
            logs.add("[ERROR] " + e.getMessage());
        }
        return logs;
    }
    
    public byte[] getLogsAsBytes(String containerId) {
        if (containerId == null) {
            return new byte[0];
        }
        List<String> logs = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        LogContainerCmd cmd = dockerClient.logContainerCmd(containerId).withStdOut(true).withStdErr(true);
        try {
            ResultCallback<Frame> callback = cmd.exec(new ResultCallback.Adapter<Frame>() {
                @Override
                public void onNext(Frame frame) {
                    if (frame != null && frame.getPayload() != null) {
                        String line = new String(frame.getPayload(), StandardCharsets.UTF_8).replaceAll("\\R$", "");
                        logs.add(line);
                    }
                }
                @Override
                public void onError(Throwable throwable) {
                    logs.add("[ERROR reading logs] " + throwable.getMessage());
                    latch.countDown();
                }
                @Override
                public void onComplete() {
                    latch.countDown();
                }
            });
            boolean completed = latch.await(10, TimeUnit.SECONDS);
            if (!completed) {
                callback.close();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logs.add("[INTERRUPTED] " + e.getMessage());
        } catch (Exception e) {
            logs.add("[ERROR] " + e.getMessage());
        }
        return String.join("\n", logs).getBytes(StandardCharsets.UTF_8);
    }

    public String createContainer(CreateContainerRequest request) {
        CreateContainerCmd cmd = dockerClient.createContainerCmd(request.getImage());
        
        if (request.getName() != null && !request.getName().isEmpty()) {
            cmd.withName(request.getName());
        }
        
        if (request.getCommand() != null && !request.getCommand().isEmpty()) {
            cmd.withCmd(request.getCommand().split("\\s+"));
        }
        
        if (request.getEnvVars() != null && !request.getEnvVars().isEmpty()) {
            cmd.withEnv(request.getEnvVars());
        }
        
        if (request.getPorts() != null && !request.getPorts().isEmpty()) {
            if (cmd.getHostConfig() != null){
                cmd.getHostConfig().withPublishAllPorts(true);
            }
            //cmd.withPublishAllPorts(true); deprecated
        }
        
        if (request.getVolumes() != null && !request.getVolumes().isEmpty()) {
            cmd.withVolumes(
                    request.getVolumes().stream().filter(this::isNotBlank)
                            .map(Volume::new).toList()
            );
        }
        
        if (request.getRestartPolicy() != null && !request.getRestartPolicy().isEmpty()) {
            String policy = request.getRestartPolicy();
            com.github.dockerjava.api.model.RestartPolicy restartPolicy = switch (policy) {
                case "always" -> com.github.dockerjava.api.model.RestartPolicy.alwaysRestart();
                case "unless-stopped" -> com.github.dockerjava.api.model.RestartPolicy.unlessStoppedRestart();
                case "on-failure" -> com.github.dockerjava.api.model.RestartPolicy.onFailureRestart(5);
                default -> com.github.dockerjava.api.model.RestartPolicy.noRestart();
            };
            // cmd.withRestartPolicy(restartPolicy); deprecated
            if (cmd.getHostConfig() != null){
                cmd.getHostConfig().withRestartPolicy(restartPolicy);
            }
        }
        
        var created = cmd.exec();
        return created.getId();
    }



    private boolean isNotBlank(String s ){
        return s != null && !s.isBlank();
    }
}
