package nl.rug.cc.services;

import nl.rug.cc.messaging.consumer.LogMessage;
import nl.rug.cc.persistence.LogMetadata;
import nl.rug.cc.persistence.LogsMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LogsMetadataService {
    private final LogsMetadataRepository logsMetadataRepositoryRepository;

    @Autowired
    public LogsMetadataService(
            LogsMetadataRepository logsMetadataRepositoryRepository
    ) {
        this.logsMetadataRepositoryRepository = logsMetadataRepositoryRepository;
    }

    @Cacheable(value = "metadataList")
    public List<LogMetadata> getAllMetadataList() {
        return logsMetadataRepositoryRepository.findAll();
    }

    @Caching(
            evict = {@CacheEvict(value = "metadataList", allEntries = true)},
            put = {@CachePut( value = "metadata", key = "#message.id")}
    )
    public LogMetadata saveMessage(LogMessage message) {
        return logsMetadataRepositoryRepository.save(message.getMetadata());
    }
}
