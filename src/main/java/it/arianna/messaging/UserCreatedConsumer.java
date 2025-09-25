package it.arianna.messaging;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserCreatedConsumer {
    private static final Logger logger = Logger.getLogger(UserCreatedConsumer.class);

    @Incoming("users-in")
    public void onMessage(UserCreatedEvent event) {
        logger.infof("Il consumer ha ricevuto l'evento: %s per user con Id: %d", event.eventType(),
                event.payload().id());
    }
}
