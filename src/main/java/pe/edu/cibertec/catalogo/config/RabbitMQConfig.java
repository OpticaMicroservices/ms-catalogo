package pe.edu.cibertec.catalogo.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {


    public static final String CATALOGO_EXCHANGE = "catalogo.exchange";


    public static final String PRODUCTO_CREADO_QUEUE = "catalogo.producto.creado";
    public static final String PRODUCTO_ACTUALIZADO_QUEUE = "catalogo.producto.actualizado";
    public static final String STOCK_ACTUALIZADO_QUEUE = "catalogo.stock.actualizado";
    public static final String PRODUCTO_ELIMINADO_QUEUE = "catalogo.producto.eliminado";

    public static final String PRODUCTO_CREADO_ROUTING_KEY = "catalogo.producto.creado";
    public static final String PRODUCTO_ACTUALIZADO_ROUTING_KEY = "catalogo.producto.actualizado";
    public static final String STOCK_ACTUALIZADO_ROUTING_KEY = "catalogo.stock.actualizado";
    public static final String PRODUCTO_ELIMINADO_ROUTING_KEY = "catalogo.producto.eliminado";


    @Bean
    public TopicExchange catalogoExchange() {
        return new TopicExchange(CATALOGO_EXCHANGE);
    }

    @Bean
    public Queue productoCreado() {
        return new Queue(PRODUCTO_CREADO_QUEUE, true); // durable = true
    }

    @Bean
    public Queue productoActualizado() {
        return new Queue(PRODUCTO_ACTUALIZADO_QUEUE, true);
    }

    @Bean
    public Queue stockActualizado() {
        return new Queue(STOCK_ACTUALIZADO_QUEUE, true);
    }

    @Bean
    public Queue productoEliminado() {
        return new Queue(PRODUCTO_ELIMINADO_QUEUE, true);
    }


    @Bean
    public Binding bindingProductoCreado(Queue productoCreado, TopicExchange catalogoExchange) {
        return BindingBuilder
                .bind(productoCreado)
                .to(catalogoExchange)
                .with(PRODUCTO_CREADO_ROUTING_KEY);
    }

    @Bean
    public Binding bindingProductoActualizado(Queue productoActualizado, TopicExchange catalogoExchange) {
        return BindingBuilder
                .bind(productoActualizado)
                .to(catalogoExchange)
                .with(PRODUCTO_ACTUALIZADO_ROUTING_KEY);
    }

    @Bean
    public Binding bindingStockActualizado(Queue stockActualizado, TopicExchange catalogoExchange) {
        return BindingBuilder
                .bind(stockActualizado)
                .to(catalogoExchange)
                .with(STOCK_ACTUALIZADO_ROUTING_KEY);
    }

    @Bean
    public Binding bindingProductoEliminado(Queue productoEliminado, TopicExchange catalogoExchange) {
        return BindingBuilder
                .bind(productoEliminado)
                .to(catalogoExchange)
                .with(PRODUCTO_ELIMINADO_ROUTING_KEY);
    }


    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}