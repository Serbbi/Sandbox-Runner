package nl.rug.cc.messaging.producer;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.sql.Timestamp;

public class NewCodeBlockMessageMetaData implements Serializable {
    @JsonProperty("start")
    private Timestamp start;

    public NewCodeBlockMessageMetaData(){}
}
