package nl.rug.cc.managers;

import lombok.extern.java.Log;
import nl.rug.cc.dtos.CodeBlockResponse;
import nl.rug.cc.dtos.ExitStatusResponse;
import nl.rug.cc.dtos.LogMessageResponse;
import nl.rug.cc.dtos.LogMetaDataResponse;
import nl.rug.cc.messaging.consumer.LogMessage;
import nl.rug.cc.messaging.producer.NewCodeBlockMessage;
import nl.rug.cc.persistence.ExitStatus;
import nl.rug.cc.persistence.LogMetadata;

public class Converter {
    public static LogMetaDataResponse logMetaDataIdsToDTO(LogMetadata logMetadataDB) {
        ExitStatusResponse exitStatusResponse = ExitStatusResponse.UNKNOWN;
        if (logMetadataDB.getStatus() != null) {
            exitStatusResponse = ExitStatusResponse.valueOf(logMetadataDB.getStatus().getValue());
        }
        return new LogMetaDataResponse(
                logMetadataDB.getId(),
                logMetadataDB.getCode(),
                (long) -0,
                (long) -0,
                (long) -0,
                exitStatusResponse,
                -1
        );
    }

    public static CodeBlockResponse logMessageToCodeBlockDTO(LogMessage logMessage) {
        return new CodeBlockResponse(
                logMessage.getId(),
                logMessage.getContent(),
                Converter.logMetaDataToDTO(logMessage.getMetadata())
        );
    }

    public static LogMetaDataResponse logMetaDataToDTO(LogMetadata logMetadataDB) {
        ExitStatusResponse exitStatusResponse = ExitStatusResponse.UNKNOWN;
        if (logMetadataDB.getStatus() != null) {
            exitStatusResponse = ExitStatusResponse.valueOf(logMetadataDB.getStatus().getValue());
        }
        return new LogMetaDataResponse(
                logMetadataDB.getId(),
                logMetadataDB.getCode(),
                logMetadataDB.getStart(),
                logMetadataDB.getEnd(),
                logMetadataDB.getDuration(),
                exitStatusResponse,
                logMetadataDB.getExitCode()
        );
    }

    public static LogMessageResponse logMessageToDTO(LogMessage logMessageDB) {
        if (logMessageDB == null) {return null;}
        LogMetadata logMetadataDB = logMessageDB.getMetadata();
        return new LogMessageResponse(
                logMessageDB.getId(),
                logMessageDB.getContent(),
                Converter.logMetaDataToDTO(logMetadataDB)
        );
    }

    public static LogMessage codeBlockMessageToLog(NewCodeBlockMessage newCodeBlockMessage) {
        LogMetadata logMetadata = new LogMetadata(newCodeBlockMessage.id());
        logMetadata.setStatus(ExitStatus.PENDING);
        logMetadata.setCode(newCodeBlockMessage.code());
        logMetadata.setExitCode(null);
        return new LogMessage(
                newCodeBlockMessage.id(),
                "",
                logMetadata
        );
    }
}
