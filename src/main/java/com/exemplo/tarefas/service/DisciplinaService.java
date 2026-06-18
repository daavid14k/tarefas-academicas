package com.exemplo.tarefas.service;

import com.exemplo.tarefas.model.Disciplina;
import com.exemplo.tarefas.repository.DisciplinaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository) {
        this.disciplinaRepository = disciplinaRepository;
    }

    // ── Listagem ──────────────────────────────────────────────────────────────

    public List<Disciplina> listarTodas() {
        return disciplinaRepository.findAll();
    }

    public Optional<Disciplina> buscarPorId(Long id) {
        return disciplinaRepository.findById(id);
    }

    // ── Persistência ─────────────────────────────────────────────────────────

    public Disciplina salvar(Disciplina disciplina) {
        return disciplinaRepository.save(disciplina);
    }

    public void excluir(Long id) {
        disciplinaRepository.deleteById(id);
    }

    // ── Frequência ────────────────────────────────────────────────────────────

    // FIX 1: @Transactional garante que o save() ocorre dentro de uma transação
    // ativa. Sem ela, em alguns cenários o Hibernate pode não persistir a
    // alteração do campo antes do redirect, resultando em contador que "não sobe".
    @Transactional
    public Disciplina incrementarFalta(Long disciplinaId) {
        Disciplina disciplina = disciplinaRepository
                .findById(disciplinaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Disciplina não encontrada com id: " + disciplinaId));

        // FIX 2: Como getFaltas() agora retorna um int primitivo, ele nunca será null.
        // A validação foi simplificada para pegar o valor numérico direto de forma segura.
        int faltasAtuais = disciplina.getFaltas();
        disciplina.setFaltas(faltasAtuais + 1);

        return disciplinaRepository.save(disciplina);
    }

    // FIX 3: método zerarFaltas — necessário para o futuro "resetar semestre"
    // e para o NotificacaoService que você já tem no projeto
    @Transactional
    public Disciplina zerarFaltas(Long disciplinaId) {
        Disciplina disciplina = disciplinaRepository
                .findById(disciplinaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Disciplina não encontrada com id: " + disciplinaId));
        disciplina.setFaltas(0);
        return disciplinaRepository.save(disciplina);
    }

    // FIX 4: método que o NotificacaoService.java (que você já tem) precisa
    // para buscar disciplinas com aula em um dia específico da semana.
    // Ex: buscarPorDiaSemana("Segunda") retorna todas com "Segunda" no campo diasSemana.
    public List<Disciplina> buscarPorDiaSemana(String dia) {
        return disciplinaRepository.findByDiasSemanaContainingIgnoreCase(dia);
    }
}