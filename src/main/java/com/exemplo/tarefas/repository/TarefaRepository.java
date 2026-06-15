package com.exemplo.tarefas.repository;

import com.exemplo.tarefas.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    
    // Busca todas as tarefas ordenadas de forma crescente por data de vencimento (usado no Calendário)
    List<Tarefa> findAllByOrderByDataVencimentoAsc();
    
    // Conta quantas tarefas possuem o status true/concluídas (usado nas Estatísticas)
    long countByStatusTrue();

    // Filtra tarefas pelo status (✨ Adicionado para corrigir o erro de compilação do TarefaService)
    List<Tarefa> findByStatus(boolean status);
}