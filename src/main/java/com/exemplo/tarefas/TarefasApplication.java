package com.exemplo.tarefas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.exemplo.tarefas")
@EnableJpaRepositories(basePackages = "com.exemplo.tarefas.repository")
public class TarefasApplication { // NOME CORRIGIDO AQUI
    public static void main(String[] args) {
        SpringApplication.run(TarefasApplication.class, args);
    }
}