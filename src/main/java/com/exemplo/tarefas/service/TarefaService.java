package com.exemplo.tarefas.service;

import com.exemplo.tarefas.model.Tarefa;
import com.exemplo.tarefas.repository.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TarefaService {

    @Autowired
    private TarefaRepository tarefaRepository;

    // Listar todas as tarefas
    public List<Tarefa> listarTodas() {
        return tarefaRepository.findAll();
    }

    // Buscar tarefa por ID (lança exceção se não encontrar)
    public Tarefa buscarPorId(Long id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarefa não encontrada com ID: " + id));
    }

    // Salvar nova tarefa ou atualizar existente
    public void salvar(Tarefa tarefa) {
        // Se o status for do tipo Boolean (objeto) e vier nulo, definimos como false
        // Se for boolean (primitivo), essa linha nem é necessária, mas assim fica seguro para ambos!
        if (tarefa.isStatus() == false) { 
            tarefa.setStatus(false);
        }
        tarefaRepository.save(tarefa);
    }

    // Excluir tarefa por ID
    public void excluir(Long id) {
        tarefaRepository.deleteById(id);
    }

    // Listar apenas pendentes
    public List<Tarefa> listarPendentes() {
        return tarefaRepository.findByStatus(false);
    }

    // Listar apenas concluídas
    public List<Tarefa> listarConcluidas() {
        return tarefaRepository.findByStatus(true);
    }
}