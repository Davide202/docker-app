package it.davidone.docker_app.service;


import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.ListContainersCmd;
import com.github.dockerjava.api.command.LogContainerCmd;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.Frame;
import it.davidone.docker_app.dto.DockerContainer;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.io.Closeable;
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
        if (id != null && !id.isEmpty()){
            cmd = cmd.withIdFilter(id);
        }
        List<Container> containers = cmd.exec();

        return containers.stream().map(DockerContainer::build).toList();
    }

    public void removeContainer(String containerId) {
        dockerClient.removeContainerCmd(containerId).exec();
    }

    public DockerContainer getContainer(String containerId) {
        return getContainers(Collections.singleton(containerId)).stream().findFirst().orElse(null);
    }

//    public List<String> getLogs(DockerContainer dc) {
//
//        LogContainerCmd cmd = dockerClient.logContainerCmd(dc.getId());
//        cmd.withStdOut(true);
//        cmd.withStdErr(true);
//        //cmd.exec() TODO
//        return new ArrayList<>();
//    }

    public List<String> getLogs(DockerContainer dc) {
        if (dc == null || dc.getId() == null) {
            return List.of();
        }

        List<String> logs = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        LogContainerCmd cmd = dockerClient.logContainerCmd(dc.getId())
                .withStdOut(true)
                .withStdErr(true)
                .withTail(200);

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
}
