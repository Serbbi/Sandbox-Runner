package nl.rug.cc.managers;

import nl.rug.cc.dtos.LogMetaDataResponse;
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
public class LogsMetadataManager {
    private final LogsMetadataRepository logsMetadataRepositoryRepository;

    @Autowired
    public LogsMetadataManager(
            LogsMetadataRepository logsMetadataRepositoryRepository
    ) {
        this.logsMetadataRepositoryRepository = logsMetadataRepositoryRepository;
    }

    @Cacheable(value = "metadataIdsList")
    public List<LogMetaDataResponse> listAllIds() {
        List<LogMetadata> metadataList = logsMetadataRepositoryRepository.findAll();
        return metadataList.stream().map(Converter::logMetaDataIdsToDTO).toList();
    }

    @Caching(
            evict = {@CacheEvict(value = "metadataIdsList", allEntries = true)},
            put = {@CachePut( value = "metadata", key = "#message.id")}
    )
    public LogMetaDataResponse saveMessage(LogMessage message) {
        return Converter.logMetaDataToDTO(logsMetadataRepositoryRepository.save(message.getMetadata()));
    }
}
