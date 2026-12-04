package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Service.NotificadorEstudante;
import br.edu.ufcg.psoftarena.Service.ResultadoDisponivelEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
@DisplayName("Classe de testes da notificação de resultado disponível")
public class NotificacaoResultadoTests {

    @Autowired
    ApplicationEventPublisher eventPublisher;

    @Autowired
    TransactionTemplate transactionTemplate;

    @MockitoBean
    NotificadorEstudante notificadorEstudante;

    final Estudante estudante = Estudante.builder()
            .id(7L)
            .nome("Estudante A")
            .matricula("2026")
            .email("estudante@ufcg.edu.br")
            .build();

    @Test
    @DisplayName("Notifica o estudante somente depois do commit do resultado")
    void testNotificaAposCommit() {
        transactionTemplate.executeWithoutResult(status ->
                eventPublisher.publishEvent(new ResultadoDisponivelEvent(42L, estudante, false)));

        verify(notificadorEstudante).notificar(eq(estudante),
                contains("resultado da avaliação disponível para a submissão 42"));
    }

    @Test
    @DisplayName("Não notifica quando a transação do resultado é revertida")
    void testNaoNotificaComRollback() {
        transactionTemplate.executeWithoutResult(status -> {
            eventPublisher.publishEvent(new ResultadoDisponivelEvent(43L, estudante, false));
            status.setRollbackOnly();
        });

        verify(notificadorEstudante, never()).notificar(any(), anyString());
    }

    @Test
    @DisplayName("Notifica a falha com mensagem específica")
    void testNotificaFalha() {
        transactionTemplate.executeWithoutResult(status ->
                eventPublisher.publishEvent(new ResultadoDisponivelEvent(44L, estudante, true)));

        verify(notificadorEstudante).notificar(eq(estudante),
                contains("resultado da avaliação (falha) disponível para a submissão 44"));
    }
}
