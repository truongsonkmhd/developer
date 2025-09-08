package vn.gov.moit.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    private static final String DVC_QUEUE = "dvc_queue"; // Hàng đợi chính nhận message ban đầu
    private static final String RETRY_QUEUE = "retry_queue"; // Hàng đợi xử lý các message cần thử lại
    private static final String DLQ_QUEUE = "dlq_queue"; // Hàng đợi lưu message thất bại
    private static final String MAIN_EXCHANGE = "main_exchange"; // Exchange chính để gửi thông điệp vào dvc_queue
    private static final String RETRY_EXCHANGE = "retry_exchange"; // Exchange hỗ trợ retry với cơ chế delay
    private static final String DLX_EXCHANGE = "dlx_exchange"; // Dead-letter exchange để định tuyến thông điệp thất bại

    private static final String DOCUMENT04_SEND = "document04.send.retry";

    /**
     *  HÀNG ĐỢI CHÍNH
     * - durable = true: Hàng đợi được lưu trữ bền vững, không bị xóa khi RabbitMQ khởi động lại.
     * - exclusive = false: Hàng đợi có thể được sử dụng bởi nhiều kết nối.
     * - autoDelete = false: Hàng đợi không tự động xóa khi không còn consumer.
     * - arguments: Cấu hình dead-letter để chuyển thông điệp thất bại sang dlx_exchange với routing key "dlq".
     */
    @Bean
    public Queue dvcQueue() {
        return new Queue(
            DVC_QUEUE,
            true,
            false,
            false,
            Map.of("x-dead-letter-exchange", DLX_EXCHANGE, "x-dead-letter-routing-key", "dlq")
        );
    }

    /**
     * hàng đợi retry.
     * - Mục đích: Lưu trữ các thông điệp cần thử lại (do lỗi tạm thời khi xử lý ở dvc_queue).
     */
    @Bean
    public Queue retryQueue() {
        return new Queue(
            RETRY_QUEUE,
            true,
            false,
            false,
            Map.of("x-dead-letter-exchange", DLX_EXCHANGE, "x-dead-letter-routing-key", "dlq")
        );
    }

    /**
     * Định nghĩa dead-letter queue (dlq_queue).
     * - Mục đích: Lưu trữ các thông điệp không thể xử lý được sau khi thử lại hoặc lỗi vĩnh viễn.
     * - durable = true: Đảm bảo thông điệp được lưu trữ để phân tích hoặc xử lý thủ công
     */
    @Bean
    public Queue dlqQueue() {
        return new Queue(DLQ_QUEUE, true);
    }

    @Bean
    public TopicExchange mainExchange() {
        return new TopicExchange(MAIN_EXCHANGE);
    }

    @Bean
    public CustomExchange retryExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        return new CustomExchange(RETRY_EXCHANGE, "x-delayed-message", true, false, args);
    }

    @Bean
    public TopicExchange dlxExchange() {
        return new TopicExchange(DLX_EXCHANGE);
    }

    @Bean
    public Binding dvcBinding() {
        return BindingBuilder.bind(dvcQueue()).to(mainExchange()).with("dvc");
    }


    @Bean
    public Binding retryBinding() {
        return BindingBuilder.bind(retryQueue()).to(retryExchange()).with("retry").noargs();
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlqQueue()).to(dlxExchange()).with("dlq");
    }

    @Bean
    public Queue document04RetryQueue() {
        return QueueBuilder.durable(DOCUMENT04_SEND).build();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        return rabbitTemplate;
    }

}
