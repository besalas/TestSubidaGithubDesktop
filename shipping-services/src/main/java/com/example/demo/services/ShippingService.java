package com.example.demo.services;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.ShipmentRequestDTO;
import com.example.demo.dto.ShipmentResponseDTO;
import com.example.demo.entity.Shipment;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingService {

    private final ShipmentRepository shipmentRepository;
    private final WebClient.Builder webClientBuilder;

    private final String ORDER_SERVICE_URL = "http://localhost:8095/api/v1/orders/";

    public ShipmentResponseDTO createShipment(ShipmentRequestDTO requestDTO) {
        log.info("Iniciando proceso de despacho para la orden ID: {}", requestDTO.getOrderId());

        //Evitar duplicados para la misma orden
        if (shipmentRepository.findByOrderId(requestDTO.getOrderId()).isPresent()) {
            log.error("La orden {} ya tiene un envío registrado", requestDTO.getOrderId());
            throw new RuntimeException("La orden ya se encuentra en proceso de despacho.");
        }

        //que la orden exista en el microservicio de órdenes
        OrderDTO orderInfo = webClientBuilder.build().get()
                .uri(ORDER_SERVICE_URL + requestDTO.getOrderId())
                .retrieve()
                .onStatus(status -> status.equals(HttpStatus.NOT_FOUND), 
                        response -> Mono.error(new ResourceNotFoundException("La orden ID " + requestDTO.getOrderId() + " no existe.")))
                .bodyToMono(OrderDTO.class)
                .block();

        log.info("Orden validada correctamente para el cliente: {}", orderInfo.getCustomerEmail());

        //Crear el envío
        Shipment shipment = new Shipment();
        BeanUtils.copyProperties(requestDTO, shipment);
        
        // Generar datos automáticos del envío
        shipment.setTrackingNumber("TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        shipment.setStatus("PREPARANDO");
        shipment.setEstimatedDelivery(LocalDateTime.now().plusDays(3)); // estimada en 3 días

        Shipment savedShipment = shipmentRepository.save(shipment);
        log.info("Envío creado exitosamente. Número de seguimiento: {}", savedShipment.getTrackingNumber());

        return mapToResponseDTO(savedShipment);
    }

    public ShipmentResponseDTO getShipmentByTracking(String trackingNumber) {
        log.info("Buscando envío con número de seguimiento: {}", trackingNumber);
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Envío no encontrado con el código: " + trackingNumber));
        return mapToResponseDTO(shipment);
    }

    private ShipmentResponseDTO mapToResponseDTO(Shipment shipment) {
        ShipmentResponseDTO dto = new ShipmentResponseDTO();
        BeanUtils.copyProperties(shipment, dto);
        return dto;
    }
}