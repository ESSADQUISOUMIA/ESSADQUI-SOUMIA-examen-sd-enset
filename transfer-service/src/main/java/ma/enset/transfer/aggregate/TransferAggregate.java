package ma.enset.transfer.aggregate;
import ma.enset.transfer.command.*;import ma.enset.transfer.event.*;
import org.axonframework.commandhandling.CommandHandler;import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;import org.axonframework.spring.stereotype.Aggregate;
import java.math.BigDecimal;import java.util.Set;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
@Aggregate public class TransferAggregate {
 @AggregateIdentifier private String id; private String status;
 protected TransferAggregate(){}
 @CommandHandler public TransferAggregate(CreateTransferCommand c){
  if(c.amount()==null || c.amount().compareTo(new BigDecimal("100"))<=0) throw new IllegalArgumentException("Transfer amount must be strictly greater than 100 DH");
  if(!hasSufficientBalance(c.debitAccountRib(),c.amount())) throw new IllegalArgumentException("Insufficient balance (simulated check)");
  if(!"NORMAL".equalsIgnoreCase(c.type()) && !"INSTANT".equalsIgnoreCase(c.type())) throw new IllegalArgumentException("type must be NORMAL or INSTANT");
  apply(new TransferCreatedEvent(c.id(),c.beneficiaryId(),c.debitAccountRib(),c.amount(),c.description(),c.date(),c.type().toUpperCase(),"PENDING"));
 }
 @CommandHandler public void handle(ChangeTransferStatusCommand c){
  Set<String> allowed=switch(status){
   case "PENDING" -> Set.of("EXECUTED","REJECTED","CANCELED");
   default -> Set.of();
  };
  String next=c.status()==null?"":c.status().toUpperCase();
  if(!allowed.contains(next)) throw new IllegalStateException("Transition not allowed: "+status+" -> "+next);
  apply(new TransferStatusChangedEvent(id,next));
 }
 // Exam requirement: private simulated account-balance verification.
 private boolean hasSufficientBalance(String rib,BigDecimal amount){return rib!=null && rib.matches("[0-9]{24}") && amount.compareTo(new BigDecimal("10000"))<=0;}
 @EventSourcingHandler public void on(TransferCreatedEvent e){id=e.id();status=e.status();}
 @EventSourcingHandler public void on(TransferStatusChangedEvent e){status=e.status();}
}
