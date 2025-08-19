package org.ecommerce.notification;
import lombok.extern.slf4j.Slf4j;
import org.ecommerce.notification.payload.OrderEventDTO;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class OrderEventConsumer {

    //kafka listener
    @KafkaListener(topics = "microservice-order", groupId = "microservice-group")
    public void listenToOrder(OrderEventDTO orderEventDTO){
        System.out.println("Received Order Event: " + orderEventDTO.getId() + " status : " + orderEventDTO.getOrderStatus());

    }


}

