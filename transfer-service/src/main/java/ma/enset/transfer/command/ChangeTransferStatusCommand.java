package ma.enset.transfer.command;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record ChangeTransferStatusCommand(@TargetAggregateIdentifier String id,String status){}
