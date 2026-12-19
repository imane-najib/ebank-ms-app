package stage.ifm.creditservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import stage.ifm.creditservice.entities.CreditRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CreditRequestRepository extends JpaRepository<CreditRequest, Long> {


    Optional<CreditRequest> findByReference(String reference);


    List<CreditRequest> findByCustomerIdOrderBySubmittedAtDesc(
            String customerId
    );


    List<CreditRequest> findBySubmittedAtBetweenOrderBySubmittedAtDesc(
            LocalDateTime from,
            LocalDateTime to
    );
}
