package nl.rug.cc.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import nl.rug.cc.config.RabbitConfig;
import nl.rug.cc.messaging.MessageHandler;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MessageConsumer implements ChannelAwareMessageListener {
    private final MessageHandler messageHandler;
    private final ObjectMapper objectMapper;

    @Autowired
    public MessageConsumer(
            MessageHandler messageHandler,
            ObjectMapper objectMapper
    ) {
        this.messageHandler = messageHandler;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(
            queues = RabbitConfig.LOGS_QUEUE_NAME,
            ackMode = "MANUAL"
    )
    @Override
    public void onMessage(Message messagePlain, Channel channel) throws Exception {
        try {
            LogMessage message = objectMapper.readValue(messagePlain.getBody(), LogMessage.class);
            log.info("Received new message with id {}", message.getId());
            messageHandler.handle(message);
            channel.basicAck(messagePlain.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage());
            // Optionally, you can reject and requeue the message
            // channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);

            // Or reject and drop the message (not re-queued)
            // channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
        }
    }
}
