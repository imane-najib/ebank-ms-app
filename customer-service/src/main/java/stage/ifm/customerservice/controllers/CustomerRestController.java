package stage.ifm.customerservice.controllers;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import stage.ifm.customerservice.entities.Customer;
import stage.ifm.customerservice.service.CustomerService;

import java.util.List;
import java.util.Objects;

@RestController
public class CustomerRestController {

    private final CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/customers/{id}")
    public Customer findCustomerById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {

        boolean advisor = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ADVISOR")
                                || a.getAuthority().equals("ADMIN")
                );

        if (!advisor) {

            String customerId =
                    jwt.getClaimAsString("customer_id");

            if (customerId == null ||
                    !Objects.equals(
                            customerId,
                            String.valueOf(id)
                    )) {

                throw new AccessDeniedException(
                        "Accès interdit à ce client."
                );
            }
        }

        return customerService.findCustomerById(id);
    }

    @PostMapping("/customers")
    public Customer saveCustomer(
            @RequestBody Customer customer
    ) {
        return customerService.saveCustomer(
                customer.getName(),
                customer.getEmail()
        );
    }
}