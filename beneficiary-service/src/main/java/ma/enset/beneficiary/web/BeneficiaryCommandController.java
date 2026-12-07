package ma.enset.beneficiary.web;

import ma.enset.beneficiary.coreapi.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {
    private final CommandGateway commandGateway;
    public BeneficiaryCommandController(CommandGateway commandGateway) { this.commandGateway = commandGateway; }

    public record CreateRequest(String nom, String prenom, String rib, PersonType type) {}

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody CreateRequest r) {
        return commandGateway.send(new CreateBeneficiaryCommand(UUID.randomUUID().toString(),
                r.nom(), r.prenom(), r.rib(), r.type()));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handle(Exception e) { return Map.of("error", String.valueOf(e.getMessage())); }
}
