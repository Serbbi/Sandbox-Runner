package nl.rug.cc.messaging.producer;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.UUID;

public record NewCodeBlockMessage(
        @JsonProperty("id") UUID id,
        @JsonProperty("code") String code
) implements Serializable {
}
