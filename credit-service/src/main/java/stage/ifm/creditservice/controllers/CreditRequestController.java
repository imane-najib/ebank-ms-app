package stage.ifm.creditservice.controllers;



import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import stage.ifm.creditservice.dtos.*;
import stage.ifm.creditservice.enums.CreditChannel;
import stage.ifm.creditservice.service.CreditRequestService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/credits")
@CrossOrigin(origins = "http://localhost:4200")
public class CreditRequestController {

    private final CreditRequestService service;


    public CreditRequestController(
            CreditRequestService service) {

        this.service = service;
    }




    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreditResponse create(

            @Valid @RequestBody CreateCreditRequest body,
            @AuthenticationPrincipal Jwt jwt)
            {

                String customerId = requireCustomerId(jwt);

        return service.createRequest(
                body,
                customerId,
                CreditChannel.ANGULAR
        );
    }




    @GetMapping("/my-requests")
    public List<CreditResponse> mine(
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = requireCustomerId(jwt);

        return service.getMyRequests(customerId);
    }




    @GetMapping("/my-requests/{reference}")
    public CreditResponse mineByReference(

            @PathVariable String reference,

            @AuthenticationPrincipal Jwt jwt){

        String customerId = requireCustomerId(jwt);

        return service.getMyRequest(reference, customerId);
    }




    @GetMapping
    public List<CreditResponse> all(


            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {


        return service.getAllRequests(from, to);
    }



    @PutMapping("/{reference}/decision")
    public CreditResponse decide(

            @PathVariable String reference,

            @Valid @RequestBody DecisionCreditRequest body

           ) {



        return service.makeDecision(reference, body);
    }




    @GetMapping("/dashboard")
    public CreditDashboardResponse dashboard(


            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {



        return service.getDashboard(from, to);
    }

    private String requireCustomerId(Jwt jwt) {

        String customerId =
                jwt.getClaimAsString("customer_id");

        if (customerId == null || customerId.isBlank()) {
            throw new AccessDeniedException(
                    "Le claim customer_id est absent du token."
            );
        }

        return customerId;
    }

}
