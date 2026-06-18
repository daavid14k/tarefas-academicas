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
@RequestMapping("/tarefas")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping("/notificacoes")
    public String verNotificacoes(Model model) {
        List<Notificacao> lista = notificacaoService.listarTodas();
        model.addAttribute("notificacoes", lista);
        return "notificacoes"; 
    }

    @PostMapping("/notificacoes/ler-todas")
    public String marcarTodasComoLidas() {
        notificacaoService.marcarTodasComoLidas();
        return "redirect:/tarefas/notificacoes";
    }
}
