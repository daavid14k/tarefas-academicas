package com.exemplo.tarefas.controller;

import com.exemplo.tarefas.model.Tarefa;
import com.exemplo.tarefas.repository.TarefaRepository;
import com.exemplo.tarefas.repository.DisciplinaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaRepository tarefaRepository;
    private final DisciplinaRepository disciplinaRepository;

    // Construtor unificado
    public TarefaController(TarefaRepository tarefaRepository, DisciplinaRepository disciplinaRepository) {
        this.tarefaRepository = tarefaRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    // Listagem de tarefas principal
    @GetMapping("/lista")
    public String listar(Model model) {
        var tarefas = tarefaRepository.findAll();
        model.addAttribute("tarefas", tarefas);
        
        // Contadores para os cards da home
        long pendentes = tarefas.stream().filter(t -> !t.isStatus()).count();
        long concluidas = tarefas.stream().filter(t -> t.isStatus()).count();
        model.addAttribute("pendentes", pendentes);
        model.addAttribute("concluidas", concluidas);
        
        return "lista-tarefas";
    }

    // Abre o formulário de Nova Tarefa
    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("tarefa", new Tarefa());
        model.addAttribute("disciplinas", disciplinaRepository.findAll());
        return "form-tarefa";
    }

    // Salva ou atualiza a tarefa
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Tarefa tarefa, RedirectAttributes redirectAttributes) {
        tarefaRepository.save(tarefa);
        redirectAttributes.addFlashAttribute("mensagem", "Tarefa salva com sucesso!");
        return "redirect:/tarefas/lista";
    }

    // Abre o formulário de Editar Tarefa
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa inválida: " + id));
        
        model.addAttribute("tarefa", tarefa);
        model.addAttribute("disciplinas", disciplinaRepository.findAll());
        return "form-tarefa";
    }

    // Exclui uma tarefa
    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tarefaRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("mensagem", "Tarefa excluída com sucesso!");
        return "redirect:/tarefas/lista";
    }

    // Altera o status (Concluir/Reabrir)
    @GetMapping("/alterar-status/{id}")
    public String alterarStatus(@PathVariable Long id) {
        Tarefa tarefa = tarefaRepository.findById(id).orElseThrow();
        tarefa.setStatus(!tarefa.isStatus());
        tarefaRepository.save(tarefa);
        return "redirect:/tarefas/lista";
    }

    // Rota para o Calendário com busca ordenada
    @GetMapping("/calendario")
    public String exibirCalendario(Model model) {
        var tarefasOrdenadas = tarefaRepository.findAllByOrderByDataVencimentoAsc(); 
        model.addAttribute("tarefas", tarefasOrdenadas);
        return "calendario";
    }

    // Rota para as Configurações com Resumo do Semestre
    @GetMapping("/configuracoes")
    public String exibirConfiguracoes(Model model) {
        long totalTarefas = tarefaRepository.count();
        long totalConcluidas = tarefaRepository.countByStatusTrue();
        long totalPendentes = totalTarefas - totalConcluidas;
        
        // Calcula a porcentagem de progresso do semestre
        int progresso = totalTarefas > 0 ? (int) ((totalConcluidas * 100) / totalTarefas) : 0;
        
        model.addAttribute("totalTarefas", totalTarefas);
        model.addAttribute("totalConcluidas", totalConcluidas);
        model.addAttribute("totalPendentes", totalPendentes);
        model.addAttribute("progresso", progresso);
        
        return "configuracoes";
    }

    // ── ROTAS DE MANUTENÇÃO (ZONA DE PERIGO) ──

    // Remove apenas as tarefas que já foram marcadas como concluídas
    @PostMapping("/configuracoes/limpar-concluidas")
    public String limparTarefasConcluidas(RedirectAttributes redirectAttributes) {
        var concluidas = tarefaRepository.findAll().stream()
                .filter(Tarefa::isStatus)
                .toList();
        
        tarefaRepository.deleteAll(concluidas);
        redirectAttributes.addFlashAttribute("mensagem", concluidas.size() + " tarefas concluídas foram eliminadas com sucesso.");
        return "redirect:/tarefas/configuracoes";
    }

    // Reseta o sistema completo: apaga todas as tarefas e disciplinas
    @PostMapping("/configuracoes/resetar-tudo")
    public String resetarSistemaCompleto(RedirectAttributes redirectAttributes) {
        tarefaRepository.deleteAll();
        disciplinaRepository.deleteAll();
        redirectAttributes.addFlashAttribute("mensagem", "O sistema foi resetado com sucesso! Todos os dados foram limpos.");
        return "redirect:/tarefas/configuracoes";
    }
}