package ma.enset.transfer.event;
import java.math.BigDecimal;import java.time.Instant;
public record TransferCreatedEvent(String id,String beneficiaryId,String debitAccountRib,BigDecimal amount,String description,Instant date,String type,String status){}
