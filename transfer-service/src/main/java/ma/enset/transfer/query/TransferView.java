package ma.enset.transfer.query;
import java.math.BigDecimal;import java.time.Instant;
public record TransferView(String id,String beneficiaryId,String debitAccountRib,BigDecimal amount,String description,Instant date,String type,String status){}
