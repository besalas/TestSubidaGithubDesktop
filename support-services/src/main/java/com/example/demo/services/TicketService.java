package com.example.demo.services;
import com.example.demo.dto.TicketRequestDTO;
import com.example.demo.dto.TicketResponseDTO;
import com.example.demo.entity.Ticket;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.repository.TicketRepository;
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
public class TicketService {

    private final TicketRepository ticketRepository;
    private final WebClient.Builder webClientBuilder;

    private final String CATALOG_SERVICE_URL = "http://localhost:8089/api/v1/catalog/products/";

    public TicketResponseDTO createTicket(TicketRequestDTO requestDTO) {
        log.info("Iniciando creación de ticket de soporte para el producto ID: {}", requestDTO.getProductId());

        // Validación mediante WebClient
        Boolean productExists = webClientBuilder.build().get()
                .uri(CATALOG_SERVICE_URL + requestDTO.getProductId())
                .exchangeToMono(response -> {
                    if (response.statusCode().equals(HttpStatus.OK)) {
                        return Mono.just(true);
                    } else if (response.statusCode().equals(HttpStatus.NOT_FOUND)) {
                        return Mono.just(false);
                    } else {
                        return response.createException().flatMap(Mono::error);
                    }
                })
                .block();

        if (Boolean.FALSE.equals(productExists)) {
            log.error("Error al crear ticket: El producto ID {} no existe en el catálogo", requestDTO.getProductId());
            throw new ResourceNotFoundException("No se puede crear el ticket. El producto con ID " + requestDTO.getProductId() + " no existe.");
        }

        Ticket ticket = new Ticket();
        BeanUtils.copyProperties(requestDTO, ticket);
        ticket.setStatus("ABIERTO");
        ticket.setCreatedAt(LocalDateTime.now());

        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Ticket creado exitosamente con ID: {}", savedTicket.getId());

        return mapToResponseDTO(savedTicket);
    }

    public List<TicketResponseDTO> getTicketsByEmail(String email) {
        log.info("Consultando tickets para el correo: {}", email);
        return ticketRepository.findByCustomerEmail(email).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private TicketResponseDTO mapToResponseDTO(Ticket ticket) {
        TicketResponseDTO dto = new TicketResponseDTO();
        BeanUtils.copyProperties(ticket, dto);
        return dto;
    }
}