package ma.enset.beneficiary.query;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.beneficiary.coreapi.PersonType;

@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Beneficiary {
    @Id private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING) private PersonType type;
}
