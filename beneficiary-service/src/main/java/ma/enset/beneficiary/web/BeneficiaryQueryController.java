package ma.enset.beneficiary.web;

import ma.enset.beneficiary.coreapi.Queries.*;
import ma.enset.beneficiary.query.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries/queries")
public class BeneficiaryQueryController {
    private final QueryGateway queryGateway;
    public BeneficiaryQueryController(QueryGateway queryGateway) { this.queryGateway = queryGateway; }

    @GetMapping("/all")
    public CompletableFuture<List<Beneficiary>> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(Beneficiary.class));
    }
}
