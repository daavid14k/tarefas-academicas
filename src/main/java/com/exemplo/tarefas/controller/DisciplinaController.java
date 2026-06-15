package com.exemplo.tarefas.controller;

import com.exemplo.tarefas.model.Disciplina;
import com.exemplo.tarefas.repository.DisciplinaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/disciplinas")
public class DisciplinaController {

    private final DisciplinaRepository disciplinaRepository;

    // Injeção do Repository de Disciplinas
    public DisciplinaController(DisciplinaRepository disciplinaRepository) {
        this.disciplinaRepository = disciplinaRepository;
    }

    // Recebe os dados do formulário da Home e salva no banco
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("novaDisciplina") Disciplina disciplina, RedirectAttributes redirectAttributes) {
        try {
            disciplinaRepository.save(disciplina);
            redirectAttributes.addFlashAttribute("mensagem", "Disciplina '" + disciplina.getNome() + "' cadastrada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar a disciplina. Certifique-se de que o nome é válido.");
        }
        return "redirect:/"; // Redireciona de volta para a tela de Início (Home)
    }

    // Exclui uma disciplina diretamente pela listagem da Home
    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            disciplinaRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("mensagem", "Disciplina excluída com sucesso!");
        } catch (Exception e) {
            // Trata o caso de tentar excluir uma disciplina que já está amarrada a alguma tarefa (Constraint do BD)
            redirectAttributes.addFlashAttribute("erro", "Não é possível excluir esta disciplina pois existem tarefas vinculadas a ela.");
        }
        return "redirect:/"; // Redireciona de volta para a tela de Início (Home)
    }
}