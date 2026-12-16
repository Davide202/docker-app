package it.davidone.docker_app.service;


import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.ListImagesCmd;
import com.github.dockerjava.api.model.Image;
import it.davidone.docker_app.dto.DockerImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageService
{
    private final DockerClient dockerClient;

    public List<DockerImage> listImages(String imageName) throws RuntimeException {

        ListImagesCmd cmd = dockerClient.listImagesCmd();
        cmd = cmd.withShowAll(true);
        if (imageName != null) {
            cmd = cmd.withReferenceFilter(imageName);
        }
        List<Image>  images = cmd.exec();
        return images.stream().map(DockerImage::build).toList();

    }


    public void removeImage(String imageId) throws RuntimeException {
        dockerClient.removeImageCmd(imageId).exec();
    }

    public void removeImageByName(String imageName) throws RuntimeException {
       this.listImages(imageName).stream().findFirst().ifPresent(image ->
           dockerClient.removeImageCmd(image.getId()).exec());

    }

}
