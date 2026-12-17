package it.davidone.docker_app.controller;

import it.davidone.docker_app.dto.DockerContainer;
import it.davidone.docker_app.dto.CreateContainerRequest;
import it.davidone.docker_app.service.ContainerService;
import it.davidone.docker_app.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/containers")
@RequiredArgsConstructor
public class ContainersController {

    private final ContainerService containerService;
    private final ImageService imageService;

    @GetMapping
    public String showContainers(Model model) {
        model.addAttribute("containers", containerService.getContainers(null));
        model.addAttribute("selectedContainers", new ArrayList<String>());
        return "containers";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("request", new CreateContainerRequest());
        model.addAttribute("images", imageService.listImages(null));
        return "create-container";
    }

    @PostMapping("/create")
    public String createContainer(CreateContainerRequest request, Model model) {
        try {
            System.out.println("DEBUG ports=" + request.getPorts() + " type=" + (request.getPorts() != null ? request.getPorts().getClass().getName() : "null"));
            System.out.println("DEBUG volumes=" + request.getVolumes() + " type=" + (request.getVolumes() != null ? request.getVolumes().getClass().getName() : "null"));
            System.out.println("DEBUG envVars=" + request.getEnvVars() + " type=" + (request.getEnvVars() != null ? request.getEnvVars().getClass().getName() : "null"));
            
            if (request.getImage() == null || request.getImage().isEmpty()) {
                model.addAttribute("error", "Immagine richiesta è obbligatoria");
                model.addAttribute("request", request);
                model.addAttribute("images", imageService.listImages(null));
                return "create-container";
            }
            
            if (request.getEnvVars() != null) {
                for (String env : request.getEnvVars()) {
                    if (!env.contains("=")) {
                        model.addAttribute("error", "Variabile d'ambiente non valida: " + env);
                        model.addAttribute("request", request);
                        model.addAttribute("images", imageService.listImages(null));
                        return "create-container";
                    }
                }
            }
            
            if (request.getPorts() != null) {
                for (String port : request.getPorts()) {
                    if (!port.matches("^\\d+(:\\d+)?$")) {
                        model.addAttribute("error", "Formato porta non valido: " + port);
                        model.addAttribute("request", request);
                        model.addAttribute("images", imageService.listImages(null));
                        return "create-container";
                    }
                }
            }
            
            if (request.getVolumes() != null) {
                for (String vol : request.getVolumes()) {
                    if (!vol.contains(":")) {
                        model.addAttribute("error", "Formato volume non valido: " + vol);
                        model.addAttribute("request", request);
                        model.addAttribute("images", imageService.listImages(null));
                        return "create-container";
                    }
                }
            }
            
            String containerId = containerService.createContainer(request);
            if (request.isStartOnCreate()) {
                containerService.startContainer(containerId);
            }
            return "redirect:/containers";
        } catch (Exception e) {
            model.addAttribute("error", "Errore: " + e.getMessage());
            model.addAttribute("request", request);
            model.addAttribute("images", imageService.listImages(null));
            return "create-container";
        }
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

    @GetMapping("/download-logs/{id}")
    public void downloadLogs(@PathVariable String id, HttpServletResponse response) throws IOException {
        byte[] logs = containerService.getLogsAsBytes(id);
        DockerContainer container = containerService.getContainer(id);
        String filename = (container != null && container.getName() != null && !container.getName().isEmpty())
            ? container.getName().getFirst() + ".log"
            : id + ".log";
        
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getOutputStream().write(logs);
        response.getOutputStream().flush();
    }

}
