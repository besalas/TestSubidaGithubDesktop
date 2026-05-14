package com.example.demo.services;

import com.example.demo.dto.OrderDTO;
import com.example.demo.dto.PaymentRequestDTO;
import com.example.demo.dto.PaymentResponseDTO;
import com.example.demo.entity.Payment;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final WebClient.Builder webClientBuilder;

    private final String ORDER_SERVICE_URL = "http://localhost:8095/api/v1/orders/";

    public PaymentResponseDTO processPayment(PaymentRequestDTO requestDTO) {
        log.info("Iniciando procesamiento de pago para la orden ID: {}", requestDTO.getOrderId());

        // Verificar si la orden ya fue pagada
        if (paymentRepository.findByOrderId(requestDTO.getOrderId()).isPresent()) {
            log.error("La orden {} ya tiene un pago registrado", requestDTO.getOrderId());
            throw new RuntimeException("La orden ya se encuentra pagada.");
        }

        // orden remota para sacar el precio a cobrar
        OrderDTO orderInfo = webClientBuilder.build().get()
                .uri(ORDER_SERVICE_URL + requestDTO.getOrderId()) 
                .retrieve()
                .onStatus(status -> status.equals(HttpStatus.NOT_FOUND), 
                        response -> Mono.error(new ResourceNotFoundException("La orden ID " + requestDTO.getOrderId() + " no existe.")))
                .bodyToMono(OrderDTO.class)
                .block();

        // el pago
        log.info("Orden validada. Monto a cobrar: ${}", orderInfo.getTotalPrice());
        
        Payment payment = new Payment();
        BeanUtils.copyProperties(requestDTO, payment);
        payment.setAmount(orderInfo.getTotalPrice()); // el precio real desde la orden
        
        //la pasarela de pago (siempre aprobada)
        payment.setStatus("APROBADO");
        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Pago procesado exitosamente. ID de Transacción: {}", savedPayment.getId());

        return mapToResponseDTO(savedPayment);
    }

    public List<PaymentResponseDTO> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private PaymentResponseDTO mapToResponseDTO(Payment payment) {
        PaymentResponseDTO dto = new PaymentResponseDTO();
        BeanUtils.copyProperties(payment, dto);
        return dto;
    }
}