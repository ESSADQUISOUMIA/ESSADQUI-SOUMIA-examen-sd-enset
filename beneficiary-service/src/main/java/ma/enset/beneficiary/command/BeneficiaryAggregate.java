package ma.enset.beneficiary.command;

import ma.enset.beneficiary.coreapi.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

/** Aggregat Event Sourced : son etat est reconstruit a partir des evenements. */
@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;

    protected BeneficiaryAggregate() {}   // requis par Axon

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        if (cmd.nom() == null || cmd.nom().isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        if (cmd.type() == null) throw new IllegalArgumentException("Le type de personne est obligatoire");
        if (!callRibValidationService(cmd.rib())) throw new IllegalArgumentException("RIB invalide : " + cmd.rib());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent evt) { this.id = evt.id(); }

    /** POC : simule la reponse du service REST de validation de RIB (24 chiffres + cle modulo 97). */
    private boolean callRibValidationService(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) return false;
        return new BigInteger(rib).mod(BigInteger.valueOf(97)).signum() == 0;
    }
}
