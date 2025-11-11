package nl.rug.cc.managers;

import nl.rug.cc.dtos.CodeBlockRequest;
import nl.rug.cc.dtos.CodeBlockResponse;
import nl.rug.cc.messaging.MessageHandler;
import nl.rug.cc.messaging.producer.MessageProducer;
import nl.rug.cc.messaging.producer.NewCodeBlockMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CodeBlockManager {

    private final MessageProducer messageProducer;
    private final MessageHandler messageHandler;

    @Autowired
    public CodeBlockManager(
            MessageProducer messageProducer,
            MessageHandler messageHandler) {
        this.messageProducer = messageProducer;
        this.messageHandler = messageHandler;
    }

    public CodeBlockResponse execNewCodeBlock(CodeBlockRequest codeBlockRequest) {
        UUID jobId = UUID.randomUUID();
        NewCodeBlockMessage newCodeBlockMessage = new NewCodeBlockMessage(
                jobId,
                codeBlockRequest.code()
        );
        messageProducer.send(newCodeBlockMessage);

        messageHandler.handle(newCodeBlockMessage);

        return new CodeBlockResponse(jobId, "", null);
    }
}
