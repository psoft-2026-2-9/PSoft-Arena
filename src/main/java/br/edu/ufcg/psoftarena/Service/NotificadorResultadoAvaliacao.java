package br.edu.ufcg.psoftarena.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class NotificadorResultadoAvaliacao {

    private final NotificadorEstudante notificadorEstudante;

    public NotificadorResultadoAvaliacao(NotificadorEstudante notificadorEstudante) {
        this.notificadorEstudante = notificadorEstudante;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoResultadoDisponivel(ResultadoDisponivelEvent evento) {
        try {
            String mensagem = evento.isFalha()
                    ? "resultado da avaliação (falha) disponível para a submissão " + evento.getSubmissaoId()
                    : "resultado da avaliação disponível para a submissão " + evento.getSubmissaoId();
            notificadorEstudante.notificar(evento.getEstudante(), mensagem);
        } catch (RuntimeException e) {
            // Uma falha de notificação não pode desfazer uma avaliação já commitada.
            log.error("Falha ao notificar resultado da submissão {}", evento.getSubmissaoId(), e);
        }
    }
}
