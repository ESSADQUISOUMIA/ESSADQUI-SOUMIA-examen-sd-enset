package ma.enset.beneficiary.coreapi;

public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}
