package ma.enset.beneficiary.query;

import ma.enset.beneficiary.coreapi.*;
import ma.enset.beneficiary.coreapi.Queries.*;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Projection : met a jour le modele de lecture (H2/PostgreSQL) a partir des evenements. */
@Component
@Transactional
public class BeneficiaryProjection {
    private final BeneficiaryRepository repo;
    public BeneficiaryProjection(BeneficiaryRepository repo) { this.repo = repo; }

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        repo.save(new Beneficiary(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @QueryHandler
    public List<Beneficiary> handle(GetAllBeneficiariesQuery q) { return repo.findAll(); }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery q) {
        return repo.findById(q.id()).orElseThrow(() -> new IllegalArgumentException("Beneficiaire introuvable : " + q.id()));
    }
}
