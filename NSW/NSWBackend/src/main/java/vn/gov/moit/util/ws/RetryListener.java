package vn.gov.moit.util.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import vn.gov.moit.p07.Nsw07BackendService;
import vn.gov.moit.service.dto.custom.RetryMessageDto;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;

@Component
@RequiredArgsConstructor
@Slf4j
public class RetryListener {

    private static final int MAX_RETRY = 3;
    private final RabbitTemplate rabbitTemplate;
    private final Nsw07BackendService nsw07BackendService;

    private static ObjectMapper OBJECTMAPPER = new ObjectMapper();

    static {
        OBJECTMAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECTMAPPER.registerModule(new JSR310Module());
    }

    @RabbitListener(queues = "document04.send.retry")
    public void handleSendDocument04(RetryMessageDto messageDto){
        try {
            DocumentDetailDto documentDetailDto = RetryListener.OBJECTMAPPER.convertValue(messageDto.getPayload(), DocumentDetailDto.class);
            nsw07BackendService.sendDocument04(documentDetailDto);
        } catch (Exception ex){
            if(messageDto.getAttempt() < MAX_RETRY){
                messageDto.setAttempt(messageDto.getAttempt() + 1);;
                rabbitTemplate.convertAndSend("document04.send.retry", messageDto);
            } else {
                log.error("Document04 could not be sent after {} attempts – error: {}", MAX_RETRY, ex.getMessage(), ex);
            }
        }
    }
}
