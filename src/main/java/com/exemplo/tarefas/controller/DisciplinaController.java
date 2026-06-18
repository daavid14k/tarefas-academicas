package com.exemplo.tarefas.controller;

import com.exemplo.tarefas.model.Disciplina;
import com.exemplo.tarefas.service.DisciplinaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/disciplinas")
public class DisciplinaController {

    // 🟢 ATUALIZADO: Utiliza o Service para garantir que as regras de negócio e cálculo de faltas funcionem
    private final DisciplinaService disciplinaService;

    public DisciplinaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    // 🟢 ADICIONADO: Rota principal que faltava e causava o Erro 404 ao clicar na Sidebar
    @GetMapping
    public String listarDisciplinas(Model model) {
        model.addAttribute("ativo", "disciplinas"); // Mantém o item aceso na barra lateral
        model.addAttribute("disciplinas", disciplinaService.listarTodas()); // Envia a lista de matérias para a tabela
        model.addAttribute("novaDisciplina", new Disciplina()); // Objeto vazio para o formulário de cadastro (incluindo o color picker)
        return "disciplinas/lista-disciplinas"; // Caminho correto do teu HTML dentro de templates
    }

    // 🟢 ATUALIZADO: Recebe os dados do formulário (incluindo a cor escolhida) e salva
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("novaDisciplina") Disciplina disciplina, RedirectAttributes redirectAttributes) {
        try {
            disciplinaService.salvar(disciplina);
            redirectAttributes.addFlashAttribute("mensagem", "Disciplina '" + disciplina.getNome() + "' salva com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar a disciplina. Certifique-se de que os dados são válidos.");
        }
        return "redirect:/disciplinas"; // Redireciona de volta para a listagem de disciplinas
    }

    // 🟢 ATUALIZADO: Exclui a disciplina e atualiza a própria página
    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            disciplinaService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagem", "Disciplina excluída com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível excluir esta disciplina pois existem tarefas vinculadas a ela.");
        }
        return "redirect:/disciplinas"; // Redireciona de volta para a listagem de disciplinas
    }
}