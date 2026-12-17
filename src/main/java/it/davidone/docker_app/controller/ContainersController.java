package it.davidone.docker_app.controller;

import it.davidone.docker_app.dto.DockerContainer;
import it.davidone.docker_app.service.ContainerService;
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
@RequestMapping("/containers")
@RequiredArgsConstructor
public class ContainersController {

    private final ContainerService containerService;

    @GetMapping
    public String showContainers(Model model) {
        model.addAttribute("containers", containerService.getContainers(null));
        model.addAttribute("selectedContainers", new ArrayList<String>());
        return "containers";
    }

    @PostMapping("/delete")
    public String deleteSelected(@RequestParam(value = "selected", required = false) List<String> selected, Model model) {
        if (selected != null && !selected.isEmpty()) {
            selected.forEach(containerService::removeContainer);
        }
        return "redirect:/containers";
    }

    @PostMapping("/delete/{id}")
    public String deleteSingle(@PathVariable String id, Model model) {
        containerService.removeContainer(id);
        return "redirect:/containers";
    }

    @PostMapping("/start/{id}")
    public String startSingle(@PathVariable String id, Model model) {
        containerService.startContainer(id);
        return "redirect:/containers";
    }

    @PostMapping("/stop/{id}")
    public String stopSingle(@PathVariable String id, Model model) {
        containerService.stopContainer(id);
        return "redirect:/containers";
    }

    @PostMapping("/restart/{id}")
    public String restartSingle(@PathVariable String id, Model model) {
        containerService.restartContainer(id);
        return "redirect:/containers";
    }

    @GetMapping("/{id}/logs")
    public String showLogs(@PathVariable String id, Model model, @RequestParam(defaultValue = "200") int tail) {
        DockerContainer container = containerService.getContainer(id);
        if (container != null) {
            model.addAttribute("container", container);
            model.addAttribute("logs", containerService.getLogs(container, tail));
            model.addAttribute("tail", tail);
        }
        return "logs";
    }

}
