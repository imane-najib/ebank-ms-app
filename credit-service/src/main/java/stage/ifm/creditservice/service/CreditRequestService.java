package stage.ifm.creditservice.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import stage.ifm.creditservice.dtos.*;
import stage.ifm.creditservice.entities.CreditRequest;
import stage.ifm.creditservice.enums.CreditChannel;
import stage.ifm.creditservice.enums.CreditStatus;
import stage.ifm.creditservice.events.CreditEventPublisher;
import stage.ifm.creditservice.exceptions.BusinessException;
import stage.ifm.creditservice.exceptions.ResourceNotFoundException;
import stage.ifm.creditservice.repositories.CreditRequestRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CreditRequestService {

    private final CreditRequestRepository repository;
    private final CreditEventPublisher eventPublisher;

    public CreditRequestService(CreditRequestRepository repository, CreditEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }


    public CreditResponse createRequest( CreateCreditRequest creditRequest, String customerId, CreditChannel channel) {

        if (creditRequest.getAmount() == null ||
                creditRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "Le montant doit être supérieur à zéro."
            );
        }

        if (creditRequest.getDurationMonths() == null ||
                creditRequest.getDurationMonths() <= 0) {

            throw new BusinessException(
                    "La durée doit être positive."
            );
        }


        CreditRequest creditRequestRep = CreditRequest.builder()

                .reference(
                        "CR-" + UUID.randomUUID()
                                .toString()
                                .toUpperCase()
                )

                .amount(creditRequest.getAmount())

                .durationMonths(creditRequest.getDurationMonths())

                .customerId(customerId)


                .status(CreditStatus.PENDING)


                .submittedAt(LocalDateTime.now())


                .channel(channel)

                .build();


        CreditRequest saved = repository.save(creditRequestRep);

        eventPublisher.publishCreated(saved);

        return toResponse(saved);
    }



    @Transactional(readOnly = true)
    public List<CreditResponse> getMyRequests(String customerId) {

        return repository
                .findByCustomerIdOrderBySubmittedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }




    @Transactional(readOnly = true)
    public CreditResponse getMyRequest(
            String reference,
            String customerId) {

        CreditRequest request = find(reference);


        if (!request.getCustomerId().equals(customerId)) {

            throw new ResourceNotFoundException(
                    "Demande de crédit introuvable."
            );
        }

        return toResponse(request);
    }




    @Transactional(readOnly = true)
    public List<CreditResponse> getAllRequests(
            LocalDate from,
            LocalDate to) {

        validateDates(from, to);

        return filter(from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }




    public CreditResponse makeDecision(
            String reference,
            DecisionCreditRequest decision) {

        CreditRequest request = find(reference);

        if (request.getStatus() != CreditStatus.PENDING) {

            throw new BusinessException(
                    "Cette demande a déjà été traitée."
            );
        }


        if (decision.getStatus() != CreditStatus.ACCEPTED &&
                decision.getStatus() != CreditStatus.REJECTED) {

            throw new BusinessException(
                    "La décision doit être ACCEPTED ou REJECTED."
            );
        }

        if (decision.getStatus() == CreditStatus.REJECTED &&
                (decision.getReason() == null ||
                        decision.getReason().isBlank())) {

            throw new BusinessException(
                    "Un motif est obligatoire pour refuser une demande."
            );
        }

        request.setStatus(decision.getStatus());

        request.setDecisionAt(LocalDateTime.now());

        request.setDecisionReason(decision.getReason());

        CreditRequest updated = repository.save(request);
        eventPublisher.publishDecision(updated);
        return toResponse(updated);
    }




    @Transactional(readOnly = true)
    public CreditDashboardResponse getDashboard(
            LocalDate from,
            LocalDate to) {

        validateDates(from, to);

        List<CreditRequest> requests = filter(from, to);

        long pending = requests.stream()
                .filter(r -> r.getStatus() == CreditStatus.PENDING)
                .count();


        long accepted = requests.stream()
                .filter(r -> r.getStatus() == CreditStatus.ACCEPTED)
                .count();


        long rejected = requests.stream()
                .filter(r -> r.getStatus() == CreditStatus.REJECTED)
                .count();


        List<CreditRequest> treated = requests.stream()
                .filter(r -> r.getDecisionAt() != null)
                .toList();

        double averageHours = treated.stream()

                .mapToLong(r ->
                        Duration.between(
                                r.getSubmittedAt(),
                                r.getDecisionAt()
                        ).toSeconds()
                )

                .average()

                .orElse(0) / 3600.0;

        return CreditDashboardResponse.builder()

                .pendingCount(pending)

                .acceptedCount(accepted)

                .rejectedCount(rejected)

                .totalCount(requests.size())

                .averageProcessingHours(
                        BigDecimal.valueOf(averageHours)
                                .setScale(2, RoundingMode.HALF_UP)
                )

                .from(from)

                .to(to)

                .build();
    }




    private List<CreditRequest> filter(
            LocalDate from,
            LocalDate to) {


        if (from == null && to == null) {

            return repository.findAll()
                    .stream()
                    .sorted(
                            Comparator.comparing(
                                    CreditRequest::getSubmittedAt
                            ).reversed()
                    )
                    .toList();
        }

        LocalDate start = from == null
                ? LocalDate.of(1970, 1, 1)
                : from;

        LocalDate end = to == null
                ? LocalDate.now()
                : to;

        return repository
                .findBySubmittedAtBetweenOrderBySubmittedAtDesc(
                        start.atStartOfDay(),
                        end.plusDays(1).atStartOfDay().minusNanos(1)
                );
    }



    private void validateDates(
            LocalDate from,
            LocalDate to) {

        if (from != null &&
                to != null &&
                from.isAfter(to)) {

            throw new BusinessException(
                    "La date de début doit précéder la date de fin."
            );
        }
    }




    private CreditRequest find(String reference) {

        return repository.findByReference(reference)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demande introuvable : " + reference
                        )
                );
    }



    private CreditResponse toResponse(CreditRequest request) {

        return CreditResponse.builder()

                .id(request.getId())

                .reference(request.getReference())

                .amount(request.getAmount())

                .durationMonths(request.getDurationMonths())

                .customerId(request.getCustomerId())

                .status(request.getStatus())

                .submittedAt(request.getSubmittedAt())

                .decisionAt(request.getDecisionAt())

                .decisionReason(request.getDecisionReason())

                .channel(request.getChannel())

                .build();
    }

}
