package nl.rug.cc.managers;

import lombok.extern.slf4j.Slf4j;
import nl.rug.cc.dtos.LogMessageResponse;
import nl.rug.cc.messaging.consumer.LogMessage;
import nl.rug.cc.persistence.LogsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class LogsManager {
    private final LogsRepository logsRepository;
    @Autowired
    public LogsManager(
            LogsRepository logsRepository
    ) {
        this.logsRepository = logsRepository;
    }

    @CachePut(value = "messagesResponses", key = "#logMessage.id")
    public LogMessageResponse saveMessage(LogMessage logMessage) {
        // now save the logs to redis we do so by getting the previous logs and appending the new logs
        // then we save the new logs
        /* with this we solve the issue of having to worry about sticky sessions */
        LogMessage prevLogMessage = logsRepository.findLogMessageById(logMessage.getId());
        String prevLogs = "";

        if (prevLogMessage != null) prevLogs = prevLogMessage.getContent();

        logMessage.setContent(prevLogs + logMessage.getContent());
        return Converter.logMessageToDTO(logsRepository.save(logMessage));
    }

    @Cacheable(value = "messagesResponses", key = "#id")
    public LogMessageResponse getMessage(UUID id) {
        log.info("Served from the database {}", id);
        return Converter.logMessageToDTO(logsRepository.findLogMessageById(id));
    }
}
