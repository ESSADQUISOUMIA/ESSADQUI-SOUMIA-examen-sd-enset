package ma.enset.transfer.api;
import ma.enset.transfer.command.*;
import ma.enset.transfer.query.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@RestController @RequestMapping("/api/transfers")
public class TransferController {
 private final CommandGateway commands; private final QueryGateway queries;
 public TransferController(CommandGateway c,QueryGateway q){commands=c;queries=q;}
 @PostMapping public CompletableFuture<ResponseEntity<Map<String,String>>> create(@Valid @RequestBody CreateRequest r){
  String id=UUID.randomUUID().toString();
  return commands.send(new CreateTransferCommand(id,r.beneficiaryId(),r.debitAccountRib(),r.amount(),r.description(),Instant.now(),r.type()))
   .thenApply(x->ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",id,"status","PENDING")));
 }
 @PatchMapping("/{id}/status") public CompletableFuture<Map<String,String>> update(@PathVariable String id,@RequestBody StatusRequest r){
  return commands.send(new ChangeTransferStatusCommand(id,r.status())).thenApply(x->Map.of("id",id,"status",r.status()));
 }
 @GetMapping("/{id}") public CompletableFuture<TransferView> get(@PathVariable String id){return queries.query(new FindTransferQuery(id),TransferView.class);}
 @GetMapping public CompletableFuture<List<TransferView>> all(){return queries.query("findAllTransfers",org.axonframework.messaging.responsetypes.ResponseTypes.multipleInstancesOf(TransferView.class));}
 public record CreateRequest(@NotBlank String beneficiaryId,@NotBlank String debitAccountRib,@NotNull @DecimalMin("0.01") BigDecimal amount,@NotBlank String description,@NotBlank String type){}
 public record StatusRequest(@NotBlank String status){}
}
