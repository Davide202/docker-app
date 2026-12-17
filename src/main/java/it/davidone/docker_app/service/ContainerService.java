package it.davidone.docker_app.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.ListContainersCmd;
import com.github.dockerjava.api.command.LogContainerCmd;
import com.github.dockerjava.api.model.AccessMode;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Ports;
import com.github.dockerjava.api.model.RestartPolicy;
import com.github.dockerjava.api.model.Volume;
import it.davidone.docker_app.dto.CreateContainerRequest;
import it.davidone.docker_app.dto.DockerContainer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ContainerService {

    private final DockerClient dockerClient;

    public List<DockerContainer> getContainers(Collection<String> id) {
        ListContainersCmd cmd = dockerClient.listContainersCmd();
        cmd = cmd.withShowAll(true);
        if (id != null && !id.isEmpty()) {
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
        return readLogs(dockerClient.logContainerCmd(dc.getId())
                .withStdOut(true).withStdErr(true).withTail(tail));
    }

    public byte[] getLogsAsBytes(String containerId) {
        if (containerId == null) {
            return new byte[0];
        }
        List<String> logs = readLogs(dockerClient.logContainerCmd(containerId)
                .withStdOut(true).withStdErr(true));
        return String.join("\n", logs).getBytes(StandardCharsets.UTF_8);
    }

    private List<String> readLogs(LogContainerCmd cmd) {
        List<String> logs = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        try {
            ResultCallback<Frame> callback = cmd.exec(new ResultCallback.Adapter<Frame>() {
                @Override
                public void onNext(Frame frame) {
                    if (frame != null && frame.getPayload() != null) {
                        String line = new String(frame.getPayload(), StandardCharsets.UTF_8)
                                .replaceAll("\\R$", "");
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

    public String createContainer(CreateContainerRequest request) {
        CreateContainerCmd cmd = dockerClient.createContainerCmd(request.getImage());

        HostConfig hostConfig = cmd.getHostConfig();
        if (hostConfig == null) {
            hostConfig = new HostConfig();
            cmd.withHostConfig(hostConfig);
        }

        if (isNotBlank(request.getName())) {
            cmd.withName(request.getName().trim());
        }

        if (isNotBlank(request.getCommand())) {
            cmd.withCmd(request.getCommand().trim().split("\\s+"));
        }

        if (request.getEnvVars() != null && !request.getEnvVars().isEmpty()) {
            List<String> env = request.getEnvVars().stream()
                    .filter(this::isNotBlank)
                    .map(String::trim)
                    .toList();
            if (!env.isEmpty()) {
                cmd.withEnv(env);
            }
        }

        if (request.getPorts() != null && !request.getPorts().isEmpty()) {
            Ports ports = createPorts(request.getPorts());
            if (!ports.getBindings().isEmpty()) {
                hostConfig.withPortBindings(ports);
                cmd.withExposedPorts(
                        ports.getBindings().keySet().toArray(new ExposedPort[0]));
            }
        }

        if (request.getVolumes() != null && !request.getVolumes().isEmpty()) {
            List<Bind> binds = createBinds(request.getVolumes());
            if (!binds.isEmpty()) {
                hostConfig.withBinds(binds.toArray(new Bind[0]));
                cmd.withVolumes(binds.stream()
                        .map(Bind::getVolume)
                        .toList());
            }
        }

        if (isNotBlank(request.getRestartPolicy())) {
            RestartPolicy restartPolicy = switch (request.getRestartPolicy().trim()) {
                case "always" -> RestartPolicy.alwaysRestart();
                case "unless-stopped" -> RestartPolicy.unlessStoppedRestart();
                case "on-failure" -> RestartPolicy.onFailureRestart(5);
                case "no" -> RestartPolicy.noRestart();
                default -> throw new IllegalArgumentException(
                        "Restart policy non valida: " + request.getRestartPolicy());
            };
            hostConfig.withRestartPolicy(restartPolicy);
        }

        var created = cmd.exec();
        return created.getId();
    }

    private Ports createPorts(List<String> portMappings) {
        Ports ports = new Ports();
        for (String mapping : portMappings) {
            if (!isNotBlank(mapping)) {
                continue;
            }
            String[] split = mapping.trim().split(":");
            ExposedPort exposedPort;
            Ports.Binding binding;
            try {
                switch (split.length) {
                    case 2 -> {
                        // host:container, es. 8080:80
                        exposedPort = ExposedPort.tcp(parsePort(split[1], mapping));
                        binding = new Ports.Binding(null,
                                String.valueOf(parsePort(split[0], mapping)));
                    }
                    case 3 -> {
                        // ip:host:container, es. 127.0.0.1:8080:80
                        exposedPort = ExposedPort.tcp(parsePort(split[2], mapping));
                        binding = new Ports.Binding(split[0].trim(),
                                String.valueOf(parsePort(split[1], mapping)));
                    }
                    default -> throw new IllegalArgumentException(
                            "Formato porta non valido: " + mapping + " (usa host:container)");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Porta non numerica in: " + mapping + " (usa host:container)");
            }
            ports.bind(exposedPort, binding);
        }
        return ports;
    }

    private int parsePort(String value, String mapping) {
        int port = Integer.parseInt(value.trim());
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException(
                    "Porta fuori intervallo in: " + mapping + " (1-65535)");
        }
        return port;
    }

    private List<Bind> createBinds(List<String> volumeMappings) {
        List<Bind> binds = new ArrayList<>();
        for (String mapping : volumeMappings) {
            if (!isNotBlank(mapping)) {
                continue;
            }
            String[] split = mapping.trim().split(":");
            switch (split.length) {
                case 2 -> binds.add(new Bind(
                        split[0].trim(),
                        new Volume(split[1].trim())));
                case 3 -> {
                    AccessMode mode = switch (split[2].trim()) {
                        case "ro" -> AccessMode.ro;
                        case "rw" -> AccessMode.rw;
                        default -> throw new IllegalArgumentException(
                                "Modo volume non valido: " + mapping + " (usa ro o rw)");
                    };
                    binds.add(new Bind(
                            split[0].trim(),
                            new Volume(split[1].trim()),
                            mode));
                }
                default -> throw new IllegalArgumentException(
                        "Formato volume non valido: " + mapping
                                + " (usa host:container oppure host:container:ro)");
            }
        }
        return binds;
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }
}