package com.exemplo.tarefas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.LocalTime;

@Entity
@Table(name = "disciplinas")
public class Disciplina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 7)
    private String cor;

    @Column(name = "dias_semana")
    private String diasSemana;

    @Column(name = "horario_inicio")
    private LocalTime horarioInicio;

    private int faltas;

    @Column(name = "media_minima")
    private Double mediaMinima;

    @Column(name = "total_aulas")
    private Integer totalAulas;

    // Construtor padrão necessário para o JPA
    public Disciplina() {
    }

    public Disciplina(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    // Getters e Setters originais
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Novos Getters e Setters exigidos pelos Services
    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getDiasSemana() {
        return diasSemana;
    }

    public void setDiasSemana(String diasSemana) {
        this.diasSemana = diasSemana;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public void setHorarioInicio(LocalTime horarioInicio) {
        this.horarioInicio = horarioInicio;
    }

    public int getFaltas() {
        return faltas;
    }

    public void setFaltas(int faltas) {
        this.faltas = faltas;
    }

    public Double getMediaMinima() {
        return mediaMinima;
    }

    public void setMediaMinima(Double mediaMinima) {
        this.mediaMinima = mediaMinima;
    }

    public Integer getTotalAulas() {
        return totalAulas;
    }

    public void setTotalAulas(Integer totalAulas) {
        this.totalAulas = totalAulas;
    }
}