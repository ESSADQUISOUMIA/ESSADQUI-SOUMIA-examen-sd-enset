package ma.enset.transfer.query;
import ma.enset.transfer.event.*;import org.axonframework.eventhandling.EventHandler;import org.axonframework.queryhandling.*;
import org.springframework.stereotype.Component;import java.util.*;import java.util.concurrent.ConcurrentHashMap;
@Component public class TransferProjection {
 private final Map<String,TransferView> store=new ConcurrentHashMap<>();
 @EventHandler public void on(TransferCreatedEvent e){store.put(e.id(),new TransferView(e.id(),e.beneficiaryId(),e.debitAccountRib(),e.amount(),e.description(),e.date(),e.type(),e.status()));}
 @EventHandler public void on(TransferStatusChangedEvent e){TransferView v=store.get(e.id());if(v!=null)store.put(e.id(),new TransferView(v.id(),v.beneficiaryId(),v.debitAccountRib(),v.amount(),v.description(),v.date(),v.type(),e.status()));}
 @QueryHandler public TransferView handle(FindTransferQuery q){return Optional.ofNullable(store.get(q.id())).orElseThrow(()->new NoSuchElementException("Transfer not found"));}
 @QueryHandler(queryName="findAllTransfers") public List<TransferView> all(){return List.copyOf(store.values());}
}
