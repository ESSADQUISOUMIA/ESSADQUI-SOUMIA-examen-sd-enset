package ma.enset.beneficiary.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom,
                                       String rib, PersonType type) {}
