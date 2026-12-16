package it.davidone.docker_app.dto;

import com.github.dockerjava.api.model.Image;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DockerImage {
    private String id;
    private String name;
    private String tag;
    private String size;
    private String created;
    public String getFullName() { return name + ":" + tag; }

    public static DockerImage build(Image image) {
        DockerImage dockerImage = new DockerImage();

        dockerImage.setId(image.getId());

        dockerImage.setName(image.getParentId());

        if (image.getRepoTags() != null) {
            dockerImage.setTag(
                    String.join(":", image.getRepoTags())
            );
        }

        if (image.getSize() != null) {
            dockerImage.setSize(image.getSize().toString());
        }

        if (image.getCreated() != null) {
            dockerImage.setCreated(new Date(image.getCreated()).toString());
        }

        return dockerImage;
    }
}
