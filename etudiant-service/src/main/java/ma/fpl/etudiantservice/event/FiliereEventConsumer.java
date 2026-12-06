
package ma.fpl.etudiantservice.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.fpl.etudiantservice.dto.FiliereEvent;
import ma.fpl.etudiantservice.entities.FiliereSnapshot;
import ma.fpl.etudiantservice.repository.FiliereSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class FiliereEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(FiliereEventConsumer.class);

    private final FiliereSnapshotRepository repository;
    private final ObjectMapper objectMapper;

    public FiliereEventConsumer(
            FiliereSnapshotRepository repository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "faculte.filieres.v1",
            groupId = "etudiant-service-group"
    )
    public void consume(String message) {
        try {
            FiliereEvent event =
                    objectMapper.readValue(message, FiliereEvent.class);

            switch (event.type()) {

                case "CREATED", "UPDATED" -> {
                    FiliereSnapshot snapshot = new FiliereSnapshot(
                            event.id(),
                            event.code(),
                            event.libelle(),
                            true
                    );

                    repository.save(snapshot);

                    log.info("Filiere {} synchronisee : id={}",
                            event.type(), event.id());
                }

                case "DELETED" -> {
                    repository.findById(event.id())
                            .ifPresent(snapshot -> {
                                snapshot.setActive(false);
                                repository.save(snapshot);
                            });

                    log.info("Filiere desactivee : id={}", event.id());
                }

                default -> log.warn(
                        "Type d'evenement inconnu : {}", event.type());
            }

        } catch (Exception e) {
            log.error("Erreur lors du traitement de l'evenement Kafka", e);
        }
    }
}
