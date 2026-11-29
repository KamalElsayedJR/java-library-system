package com.flairs.libraryapi.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Should run only AFTER the loan's transaction COMMITS, so a rolled-back borrow is never announced.
@Component
public class LoanEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoanEventPublisher.class);

    private final RabbitTemplate rabbit;

    public LoanEventPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    // Runs after transaction commit via Spring's reflective event listener
    @EventListener(condition = "#event.loanId != null")
    public void send(LoanEvent event) {
        try {
            rabbit.convertAndSend(RabbitConfig.EXCHANGE, event.routingKey(), event);
            log.debug("Sent {} for loan {}", event.routingKey(), event.loanId());
        } catch (Exception e) {
            // the loan is saved already, so a broker problem must not fail the request
            log.warn("Failed to send {} for loan {}: {}", event.routingKey(), event.loanId(), e.getMessage());
        }
    }
}