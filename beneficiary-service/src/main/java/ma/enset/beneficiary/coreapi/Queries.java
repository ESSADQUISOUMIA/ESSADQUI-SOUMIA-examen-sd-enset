package ma.enset.beneficiary.coreapi;

public final class Queries {
    private Queries() {}
    public record GetAllBeneficiariesQuery() {}
    public record GetBeneficiaryByIdQuery(String id) {}
}
