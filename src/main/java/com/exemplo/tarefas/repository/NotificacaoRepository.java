package com.exemplo.tarefas.repository;

import com.exemplo.tarefas.model.Disciplina;
import com.exemplo.tarefas.model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {
    
    // CORRIGIDO: Alinhado com o NotificacaoService para evitar erro de compilação
    List<Notificacao> findAllByOrderByDataHoraDesc();
    
    // Conta quantas notificações ainda não foram visualizadas pelo estudante (Ótimo para o Layout!)
    long countByLidaFalse();
    
    // VERIFICAÇÃO DE DUPLICIDADE (Perfeito para o motor do Scheduler)
    boolean existsByDisciplinaAndDataHoraBetween(Disciplina disciplina, LocalDateTime dataHoraStart, LocalDateTime dataHoraEnd);
}