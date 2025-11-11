package nl.rug.cc.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.UUID;

public class LogMessageResponse implements Serializable {
    @Id
    @JsonProperty("id")
    private UUID id;

    @JsonProperty("content")
    @Setter
    private String content;

    @JsonProperty("metadata")
    @Setter
    private LogMetaDataResponse metadata;

    public LogMessageResponse(
            UUID id,
            String content,
            LogMetaDataResponse metadata
    ) {
        this.id = id;
        this.content = content;
        this.metadata = metadata;
    }

    public LogMessageResponse(
    ) {
    }
}
