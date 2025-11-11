package nl.rug.cc.messaging;

import nl.rug.cc.managers.Converter;
import nl.rug.cc.managers.LogsManager;
import nl.rug.cc.managers.LogsMetadataManager;
import nl.rug.cc.messaging.consumer.LogMessage;
import nl.rug.cc.messaging.producer.NewCodeBlockMessage;
import nl.rug.cc.persistence.LogMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class MessageHandler {
    private final SimpMessagingTemplate template;
    private final LogsManager logsManager;

    private final LogsMetadataManager logsMetadataManager;

    @Autowired
    public MessageHandler(
            SimpMessagingTemplate template,
            LogsManager logsManager,
            LogsMetadataManager logsMetadataManager
    ) {
        this.template = template;
        this.logsManager = logsManager;
        this.logsMetadataManager = logsMetadataManager;
    }

    public void broadcastLogsContentUpdate(LogMessage message) {
        template.convertAndSend(
                "/topic/job/" + message.getId(),
                Converter.logMessageToCodeBlockDTO(message)
        );
    }

    public void broadcastListUpdate(LogMetadata metadata) {
        template.convertAndSend(
                "/topic/job/list",
                Converter.logMetaDataToDTO(metadata)
        );
    }

    private void saveMessage(LogMessage message) {
        logsManager.saveMessage(message);
        logsMetadataManager.saveMessage(message);
    }

    public void handle(LogMessage message) {
        this.broadcastLogsContentUpdate(message);
        this.broadcastListUpdate(message.getMetadata());
        this.saveMessage(message);
    }

    public void handle(NewCodeBlockMessage newCodeBlockMessage) {
        LogMessage converted = Converter.codeBlockMessageToLog(newCodeBlockMessage);
        this.handle(converted);
    }
}
