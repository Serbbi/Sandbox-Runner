package nl.rug.cc.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface LogsMetadataRepository extends MongoRepository<LogMetadata, UUID> {
}
