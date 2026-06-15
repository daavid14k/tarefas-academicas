package com.exemplo.tarefas.repository; // ⚠️ AJUSTADO: Alinhado com o seu pacote real

import com.exemplo.tarefas.model.Disciplina; // ⚠️ AJUSTADO: Importando a entidade correta
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {

    // Evita o cadastro de nomes duplicados, ignorando maiúsculas/minúsculas
    Optional<Disciplina> findByNomeIgnoreCase(String nome);

    // Verifica se já existe uma disciplina com esse nome
    boolean existsByNomeIgnoreCase(String nome);
}