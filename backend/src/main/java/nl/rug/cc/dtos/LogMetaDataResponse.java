package nl.rug.cc.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.UUID;

public record LogMetaDataResponse(
        @JsonProperty("id") UUID id,
        @JsonProperty("code") String code,
        @JsonProperty("start") Long start,
        @JsonProperty("end") Long end,
        @JsonProperty("duration") Long duration,
        @JsonProperty("status") ExitStatusResponse status,
        @JsonProperty("exitCode") Integer exitCode
) implements Serializable {
}
