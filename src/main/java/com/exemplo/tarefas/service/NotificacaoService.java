package com.exemplo.tarefas.service;

import com.exemplo.tarefas.model.Disciplina;
import com.exemplo.tarefas.model.Notificacao;
import com.exemplo.tarefas.repository.DisciplinaRepository;
import com.exemplo.tarefas.repository.NotificacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Motor automatizado de notificações de presença à prova de falhas de tempo.
 */
@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);
    private static final long JANELA_MINUTOS = 60L;
    private static final long TOLERANCIA_MINUTOS = 15L; // Evita disparos fora do período da aula

    private static final Map<String, String> NORMALIZACAO_DIAS = Map.ofEntries(
            Map.entry("segunda",       "segunda-feira"),
            Map.entry("segunda-feira", "segunda-feira"),
            Map.entry("seg",             "segunda-feira"),
            Map.entry("terca",           "terça-feira"),
            Map.entry("terça",           "terça-feira"),
            Map.entry("terça-feira",     "terça-feira"),
            Map.entry("terca-feira",     "terça-feira"),
            Map.entry("ter",             "terça-feira"),
            Map.entry("quarta",          "quarta-feira"),
            Map.entry("quarta-feira",    "quarta-feira"),
            Map.entry("qua",             "quarta-feira"),
            Map.entry("quinta",          "quinta-feira"),
            Map.entry("quinta-feira",    "quinta-feira"),
            Map.entry("qui",             "quinta-feira"),
            Map.entry("sexta",           "sexta-feira"),
            Map.entry("sexta-feira",     "sexta-feira"),
            Map.entry("sex",             "sexta-feira"),
            Map.entry("sabado",          "sábado"),
            Map.entry("sábado",          "sábado"),
            Map.entry("sab",             "sábado"),
            Map.entry("domingo",         "domingo"),
            Map.entry("dom",             "domingo")
    );

    private final DisciplinaRepository disciplinaRepository;
    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(DisciplinaRepository disciplinaRepository,
                              NotificacaoRepository notificacaoRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.notificacaoRepository = notificacaoRepository;
    }

    @Scheduled(fixedDelay = 10000) 
    @Transactional
    public void verificarNotificacoesDePresenca() {
        LocalDateTime agora  = LocalDateTime.now();
        LocalDate hoje       = agora.toLocalDate();
        LocalTime horaAtual  = agora.toLocalTime();

        String diaHoje = hoje
                .getDayOfWeek()
                .getDisplayName(TextStyle.FULL, new Locale("pt", "BR"))
                .toLowerCase();

        log.info("[NotificacaoService] Verificando notificações — {} {}", hoje, horaAtual);

        List<Disciplina> todasDisciplinas = disciplinaRepository.findAll();

        for (Disciplina disciplina : todasDisciplinas) {
            try {
                processarDisciplina(disciplina, diaHoje, hoje, horaAtual);
            } catch (Exception e) {
                log.error("[NotificacaoService] Erro ao processar disciplina id={} nome='{}': {}",
                        disciplina.getId(), disciplina.getNome(), e.getMessage(), e);
            }
        }
    }

    private void processarDisciplina(Disciplina disciplina,
                                     String diaHoje,
                                     LocalDate hoje,
                                     LocalTime horaAtual) {

        // 1. Guarda nulos defensivamente
        if (disciplina.getDiasSemana() == null || disciplina.getHorarioInicio() == null) {
            return;
        }

        // 2. Verifica se a disciplina possui aula no dia de hoje
        if (!temAulaHoje(disciplina.getDiasSemana(), diaHoje)) {
            return;
        }

        // 3. Define o exato minuto do gatilho (Início + 60 min)
        LocalTime horarioGatilho = disciplina.getHorarioInicio().plusMinutes(JANELA_MINUTOS);
        LocalTime limiteGatilho  = horarioGatilho.plusMinutes(TOLERANCIA_MINUTOS);

        // CORREÇÃO DA JANELA TEMPORAL: O disparo só acontece se estiver dentro da janela permitida de hoje
        if (horaAtual.isBefore(horarioGatilho)) {
            log.debug("[NotificacaoService] Disciplina '{}' ignorada: Ainda não deu o tempo de 1h de aula.", disciplina.getNome());
            return;
        }
        
        if (horaAtual.isAfter(limiteGatilho)) {
            log.debug("[NotificacaoService] Disciplina '{}' ignorada: O horário ideal de notificação já expirou hoje.", disciplina.getNome());
            return;
        }

        // 4. Impede a criação de duplicados para o mesmo dia
        if (jaExisteNotificacaoHoje(disciplina, hoje)) {
            log.debug("[NotificacaoService] Disciplina '{}' ignorada: Já existe notificação salva para hoje.", disciplina.getNome());
            return;
        }

        // 5. Cria e persiste a nova notificação
        Notificacao notificacao = new Notificacao();
        notificacao.setDisciplina(disciplina);
        
        // ⚠️ ATENÇÃO: Verifique se sua entidade usa 'dataHora' ou 'dataCriacao' para evitar erro 500 no Thymeleaf
        notificacao.setDataHora(LocalDateTime.now()); 
        notificacao.setLida(false);
        notificacao.setMensagem(construirMensagem(disciplina));

        notificacaoRepository.save(notificacao);
        log.info("[NotificacaoService] ✅ Notificação gerada com sucesso — Disciplina='{}'", disciplina.getNome());
    }

    private boolean temAulaHoje(String diasSemana, String diaHoje) {
        if (diasSemana == null) return false;
        String[] tokens = diasSemana.split(",");
        for (String token : tokens) {
            String normalizado = normalizarDia(token);
            // Verifica tanto a versão curta ("terça") quanto a longa ("terça-feira")
            if (diaHoje.equalsIgnoreCase(normalizado) || diaHoje.contains(normalizado)) {
                return true;
            }
        }
        return false;
    }

    private String normalizarDia(String token) {
        if (token == null) return "";
        String chave = token.trim().toLowerCase();
        return NORMALIZACAO_DIAS.getOrDefault(chave, chave);
    }

    private boolean jaExisteNotificacaoHoje(Disciplina disciplina, LocalDate hoje) {
        LocalDateTime inicioDoDia = hoje.atStartOfDay();
        LocalDateTime fimDoDia   = hoje.atTime(LocalTime.MAX);
        return notificacaoRepository.existsByDisciplinaAndDataHoraBetween(disciplina, inicioDoDia, fimDoDia);
    }

    private String construirMensagem(Disciplina disciplina) {
        return String.format(
                "📚 Lembrete: A aula de '%s' (início às %s) já iniciou há %d minutos. " +
                "Se você faltou hoje, lembre-se de registrar a falta no seu painel principal!",
                disciplina.getNome(), disciplina.getHorarioInicio(), JANELA_MINUTOS
        );
    }

    public List<Notificacao> listarTodas() {
        return notificacaoRepository.findAllByOrderByDataHoraDesc();
    }

    public long contarNaoLidas() {
        return notificacaoRepository.countByLidaFalse();
    }

    @Transactional
    public void marcarTodasComoLidas() {
        List<Notificacao> todasNotificacoes = notificacaoRepository.findAll();
        todasNotificacoes.forEach(notif -> {
            if (!notif.isLida()) {
                notif.setLida(true);
            }
        });
        notificacaoRepository.saveAll(todasNotificacoes);
    }
}