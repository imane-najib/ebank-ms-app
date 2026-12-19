package stage.ifm.creditservice.controllers;



import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import stage.ifm.creditservice.dtos.*;
import stage.ifm.creditservice.enums.CreditChannel;
import stage.ifm.creditservice.security.DevUserResolver;
import stage.ifm.creditservice.service.CreditRequestService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/credits")
@CrossOrigin(origins = "http://localhost:4200")
public class CreditRequestController {

    private final CreditRequestService service;

    private final DevUserResolver userResolver;

    public CreditRequestController(
            CreditRequestService service,
            DevUserResolver userResolver) {

        this.service = service;
        this.userResolver = userResolver;
    }




    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreditResponse create(

            @Valid @RequestBody CreateCreditRequest body,

            @RequestHeader(
                    value = "X-User-Id",
                    required = false
            ) String userId) {

        String customerId = userResolver.requireUserId(userId);

        return service.createRequest(
                body,
                customerId,
                CreditChannel.ANGULAR
        );
    }




    @GetMapping("/my-requests")
    public List<CreditResponse> mine(

            @RequestHeader(
                    value = "X-User-Id",
                    required = false
            ) String userId) {

        String customerId = userResolver.requireUserId(userId);

        return service.getMyRequests(customerId);
    }




    @GetMapping("/my-requests/{reference}")
    public CreditResponse mineByReference(

            @PathVariable String reference,

            @RequestHeader(
                    value = "X-User-Id",
                    required = false
            ) String userId) {

        String customerId = userResolver.requireUserId(userId);

        return service.getMyRequest(reference, customerId);
    }




    @GetMapping
    public List<CreditResponse> all(

            @RequestHeader(
                    value = "X-User-Role",
                    required = false
            ) String role,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        userResolver.requireAdvisor(role);

        return service.getAllRequests(from, to);
    }



    @PutMapping("/{reference}/decision")
    public CreditResponse decide(

            @PathVariable String reference,

            @Valid @RequestBody DecisionCreditRequest body,

            @RequestHeader(
                    value = "X-User-Role",
                    required = false
            ) String role) {

        userResolver.requireAdvisor(role);

        return service.makeDecision(reference, body);
    }




    @GetMapping("/dashboard")
    public CreditDashboardResponse dashboard(

            @RequestHeader(
                    value = "X-User-Role",
                    required = false
            ) String role,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        userResolver.requireAdvisor(role);

        return service.getDashboard(from, to);
    }

}
