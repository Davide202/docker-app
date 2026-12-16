package it.davidone.docker_app.controller;

import it.davidone.docker_app.dto.DockerVolume;
import it.davidone.docker_app.service.VolumeService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/volumes")
@RequiredArgsConstructor
public class VolumesController {

    private final VolumeService volumeService;

    @GetMapping
    public String showVolumes(Model model) {
        model.addAttribute("volumes", volumeService.getVolumes());
        model.addAttribute("selectedVolumes", new ArrayList<String>());
        return "volumes";
    }

    @PostMapping("/delete")
    public String deleteSelected(@RequestParam(value = "selected", required = false) List<String> selected, Model model) {
        if (selected != null && !selected.isEmpty()) {
            selected.forEach(volumeService::delete);
        }
        return "redirect:/volumes";
    }

    @PostMapping("/delete/{name}")
    public String deleteSingle(@PathVariable String name, Model model) {
        volumeService.delete(name);
        return "redirect:/volumes";
    }


}
