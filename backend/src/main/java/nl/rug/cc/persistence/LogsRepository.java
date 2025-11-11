package nl.rug.cc.persistence;

import nl.rug.cc.messaging.consumer.LogMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface LogsRepository extends MongoRepository<LogMessage, UUID> {
    LogMessage findLogMessageById(UUID id);
}
