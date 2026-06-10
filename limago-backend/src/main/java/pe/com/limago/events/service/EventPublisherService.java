package pe.com.limago.events.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.com.limago.events.entity.EventPublication;
import pe.com.limago.events.entity.OperationalEvent;
import pe.com.limago.events.repository.EventPublicationRepository;

@Service
@RequiredArgsConstructor
public class EventPublisherService {

    private final EventPublicationRepository eventPublicationRepository;

    public void publishEvent(OperationalEvent event, String topic) {
        // Simulación de envío a un bus de eventos (ej. Kafka)
        EventPublication publication = new EventPublication();
        publication.setEvent(event);
        publication.setTopicName(topic);
        publication.setMessageKey(event.getCorrelationId() != null ? event.getCorrelationId().toString() : null);
        
        eventPublicationRepository.save(publication);
    }
}
