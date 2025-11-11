package nl.rug.cc.services;

import lombok.extern.slf4j.Slf4j;
import nl.rug.cc.messaging.consumer.LogMessage;
import nl.rug.cc.persistence.LogsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class LogsService {
    private final RedisTemplate<String, String> redisTemplate;
    private final LogsRepository logsRepository;
    @Autowired
    public LogsService(
            RedisTemplate<String, String> redisTemplate,
            LogsRepository logsRepository
    ) {
        this.redisTemplate = redisTemplate;
        this.logsRepository = logsRepository;
    }

    @CachePut(value = "messages", key = "#logMessage.id")
    public LogMessage saveMessage(LogMessage logMessage) {
        // now save the logs to redis we do so by getting the previous logs and appending the new logs
        // then we save the new logs
        /* with this we solve the issue of having to worry about sticky sessions */
        LogMessage prevLogMessage = logsRepository.findLogMessageById(logMessage.getId());
        String prevLogs = "";

        if (prevLogMessage != null) prevLogs = prevLogMessage.getContent();

        logMessage.setContent(prevLogs + logMessage.getContent());
        return logsRepository.save(logMessage);
    }

    @Cacheable(value = "messages", key = "#id")
    public LogMessage getMessage(UUID id) {
        log.info("Served from the database {}", id);
        return logsRepository.findLogMessageById(id);
    }
}
