
package ma.fpl.filiereservice.event;

import ma.fpl.filiereservice.entities.Filiere;
import ma.fpl.filiereservice.repository.FiliereRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class FiliereStartupSync {

    private static final Logger log =
            LoggerFactory.getLogger(FiliereStartupSync.class);

    private final FiliereRepository repository;
    private final ApplicationEventPublisher events;

    public FiliereStartupSync(
            FiliereRepository repository,
            ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void synchronize() {

        var filieres = repository.findAll();

        log.info("Nombre de filieres a synchroniser : {}", filieres.size());

        for (Filiere filiere : filieres) {

            FiliereEvent event = new FiliereEvent(
                    "CREATED",
                    filiere.getId(),
                    filiere.getCode(),
                    filiere.getLibelle(),
                    Instant.now()
            );

            events.publishEvent(event);

            log.info("Evenement CREATED publie pour id={}", filiere.getId());
        }

        log.info("Synchronisation initiale des filieres terminee");
    }
}
