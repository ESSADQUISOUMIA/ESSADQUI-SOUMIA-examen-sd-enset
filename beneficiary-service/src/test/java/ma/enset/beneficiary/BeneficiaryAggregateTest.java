package ma.enset.beneficiary;

import ma.enset.beneficiary.command.BeneficiaryAggregate;
import ma.enset.beneficiary.coreapi.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {
    static final String VALID_RIB = "007810123456789012345622";
    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach void setUp() { fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class); }

    @Test void createWithValidRib_emitsEvent() {
        fixture.givenNoPriorActivity()
               .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", VALID_RIB, PersonType.PHYSIQUE))
               .expectSuccessfulHandlerExecution()
               .expectEvents(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test void createWithInvalidRib_isRejected() {
        fixture.givenNoPriorActivity()
               .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", "123", PersonType.PHYSIQUE))
               .expectException(IllegalArgumentException.class).expectNoEvents();
    }

    @Test void createWithWrongKey_isRejected() {
        fixture.givenNoPriorActivity()
               .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", "007810123456789012345623", PersonType.MORALE))
               .expectException(IllegalArgumentException.class);
    }
}
