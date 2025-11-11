package nl.rug.cc.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record CodeBlockRequest(
        @JsonProperty("code")
        @NotNull
        @NotBlank
        String code
) implements Serializable {
}
