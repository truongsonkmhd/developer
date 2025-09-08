package vn.gov.moit.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    private static final String DVC_QUEUE = "dvc_queue";
    private static final String RETRY_QUEUE = "retry_queue";
    private static final String DLQ_QUEUE = "dlq_queue";

    @Bean
    public Queue dvcQueue() {
        return new Queue(
            DVC_QUEUE,
            true,
            false,
            false,
            Map.of("x-dead-letter-exchange", "dlx_exchange", "x-dead-letter-routing-key", "dlq")
        );
    }

    @Bean
    public Queue retryQueue() {
        return new Queue(
            RETRY_QUEUE,
            true,
            false,
            false,
            Map.of("x-dead-letter-exchange", "dlx_exchange", "x-dead-letter-routing-key", "dlq")
        );
    }

    @Bean
    public Queue dlqQueue() {
        return new Queue(DLQ_QUEUE, true);
    }

    @Bean
    public CustomExchange retryExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        return new CustomExchange("retry_exchange", "x-delayed-message", true, false, args);
    }

    @Bean
    public Binding retryBinding() {
        return BindingBuilder.bind(retryQueue()).to(retryExchange()).with("retry").noargs();
    }

    @Bean
    public TopicExchange dlxExchange() {
        return new TopicExchange("dlx_exchange");
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlqQueue()).to(dlxExchange()).with("dlq");
    }
}
