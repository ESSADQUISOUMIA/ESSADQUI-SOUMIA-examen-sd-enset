package ma.enset.transfer.command;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.math.BigDecimal;import java.time.Instant;
public record CreateTransferCommand(@TargetAggregateIdentifier String id,String beneficiaryId,String debitAccountRib,BigDecimal amount,String description,Instant date,String type){}
