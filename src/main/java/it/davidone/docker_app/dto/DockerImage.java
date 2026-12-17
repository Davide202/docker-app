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
    public String getFullName() {
        if (this.name == null || this.name.isEmpty()) {
            return this.tag;
        }
        return this.name + ":" + this.tag;
    }

    public static DockerImage build(Image image) {
        DockerImage dockerImage = new DockerImage();

        dockerImage.setId(image.getId());

        String[] repoTags = image.getRepoTags();
        if (repoTags != null && repoTags.length > 0) {
            String firstTag = repoTags[0];
            System.out.println("[DEBUG] firstTag='" + firstTag + "' length=" + firstTag.length());
            int colonIndex = firstTag.lastIndexOf(':');
            if (colonIndex > 0) {
                String namePart = firstTag.substring(0, colonIndex);
                String tagPart = firstTag.substring(colonIndex + 1);
                System.out.println("[DEBUG] name='" + namePart + "' tag='" + tagPart + "'");
                dockerImage.setName(namePart);
                dockerImage.setTag(tagPart);
            } else {
                dockerImage.setName(firstTag);
                dockerImage.setTag("latest");
            }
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
