package com.besitosdenuez.heladeria.config;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class MessagingRoutes extends RouteBuilder {
    @Override
    public void configure() {
        from("direct:venta-creada")
                .routeId("venta-creada-rabbitmq")
                .marshal().json(JsonLibrary.Jackson)
                .to("spring-rabbitmq:heladeria.eventos?queues=heladeria.ventas&routingKey=venta.creada&autoDeclare=true");

        from("direct:ticket-eliminado")
                .routeId("ticket-eliminado-rabbitmq")
                .marshal().json(JsonLibrary.Jackson)
                .to("spring-rabbitmq:heladeria.eventos?queues=heladeria.tickets&routingKey=ticket.eliminado&autoDeclare=true");

        from("spring-rabbitmq:heladeria.eventos?queues=heladeria.ventas&routingKey=venta.creada&autoDeclare=true")
                .routeId("venta-creada-consumidor")
                .log("Evento venta.creada recibido por Camel: ${body}");

        from("spring-rabbitmq:heladeria.eventos?queues=heladeria.tickets&routingKey=ticket.eliminado&autoDeclare=true")
                .routeId("ticket-eliminado-consumidor")
                .log("Evento ticket.eliminado recibido por Camel: ${body}");
    }
}
