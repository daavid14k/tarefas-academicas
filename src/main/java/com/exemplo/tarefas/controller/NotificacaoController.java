package com.exemplo.tarefas.controller;

import com.exemplo.tarefas.model.Notificacao;
import com.exemplo.tarefas.service.NotificacaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/notificacoes") // 🟢 AJUSTADO: Removido o "/tarefas" para alinhar com a Sidebar
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping // 🟢 AJUSTADO: Responde direto no endereço "/notificacoes"
    public String verNotificacoes(Model model) {
        List<Notificacao> lista = notificacaoService.listarTodas();
        model.addAttribute("notificacoes", lista);
        model.addAttribute("ativo", "notificacoes"); // 🟢 ADICIONADO: Mantém o item aceso na sidebar
        return "notificacoes"; 
    }

    @PostMapping("/ler-todas") // 🟢 AJUSTADO: Rota simplificada
    public String marcarTodasComoLidas() {
        notificacaoService.marcarTodasComoLidas();
        return "redirect:/notificacoes"; // 🟢 AJUSTADO: Redirecionamento corrigido
    }
}