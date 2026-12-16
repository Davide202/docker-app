package it.davidone.docker_app.demo;


import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/demo")
public class HomeController {

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "Mondo") String nome,
            Model model) {
        model.addAttribute("nome", nome);
        model.addAttribute("citta", List.of("Pescara", "Roma", "Milano"));
        return "index";
    }
}

