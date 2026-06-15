package com.exemplo.tarefas.controller;

import com.exemplo.tarefas.model.Disciplina;
import com.exemplo.tarefas.repository.DisciplinaRepository;
import com.exemplo.tarefas.repository.TarefaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final TarefaRepository tarefaRepository;
    private final DisciplinaRepository disciplinaRepository;

    public HomeController(TarefaRepository tarefaRepository, DisciplinaRepository disciplinaRepository) {
        this.tarefaRepository = tarefaRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        var tarefas = tarefaRepository.findAll();
        
        // Mantém os contadores dos cards funcionando
        model.addAttribute("totalTarefas", tarefas.size());
        model.addAttribute("concluidas", tarefas.stream().filter(t -> t.isStatus()).count());
        model.addAttribute("pendentes", tarefas.stream().filter(t -> !t.isStatus()).count());

        // Envia a lista de disciplinas e o objeto de cadastro para a página
        model.addAttribute("disciplinas", disciplinaRepository.findAll());
        model.addAttribute("novaDisciplina", new Disciplina());

        return "home";
    }
}