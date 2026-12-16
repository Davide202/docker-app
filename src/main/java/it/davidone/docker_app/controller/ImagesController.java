package it.davidone.docker_app.controller;

import it.davidone.docker_app.dto.DockerImage;
import it.davidone.docker_app.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/images")
@RequiredArgsConstructor
public class ImagesController {

    private final ImageService imageService;

    @GetMapping
    public String showImages(Model model) {

        model.addAttribute("images", imageService.listImages(null));
        model.addAttribute("selectedImages", new ArrayList<>());
        return "images";
    }

    @PostMapping("/delete")
    public String deleteSelected(@RequestParam(value = "selected", required = false) List<String> selected, Model model) {
        if (selected != null && !selected.isEmpty()) {
            selected.forEach(imageService::removeImage);
        }
        return "redirect:/images";
    }

    @PostMapping("/delete/{id}")
    public String deleteSingle(@PathVariable String id, Model model) {
        imageService.removeImage(id);
        return "redirect:/images";
    }


}
