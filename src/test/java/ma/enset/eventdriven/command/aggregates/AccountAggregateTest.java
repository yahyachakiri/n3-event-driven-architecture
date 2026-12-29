package ma.enset.eventdriven.command.aggregates;

import ma.enset.eventdriven.command.commands.AddAccountCommand;
import ma.enset.eventdriven.command.commands.CreditAccountCommand;
import ma.enset.eventdriven.command.commands.DebitAccountCommand;
import ma.enset.eventdriven.command.commands.UpdateAccountStatusCommand;
import ma.enset.eventdriven.common.enums.AccountStatus;
import ma.enset.eventdriven.common.events.AccountActivatedEvent;
import ma.enset.eventdriven.common.events.AccountCreatedEvent;
import ma.enset.eventdriven.common.events.AccountCreditedEvent;
import ma.enset.eventdriven.common.events.AccountDebitedEvent;
import ma.enset.eventdriven.common.events.AccountStatusUpdatedEvent;
import ma.enset.eventdriven.common.exceptions.BusinessRuleException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class AccountAggregateTest {

    private static final String ID = "compte-1";
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal THIRTY = new BigDecimal("30");
    private static final AccountCreatedEvent CREATED =
            new AccountCreatedEvent(ID, HUNDRED, "MAD", AccountStatus.CREATED);
    private static final AccountActivatedEvent ACTIVATED = new AccountActivatedEvent(ID, AccountStatus.ACTIVATED);

    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void createsAndActivatesAccount() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(ID, HUNDRED, "MAD"))
                .expectEvents(CREATED, ACTIVATED);
    }

    @Test
    void rejectsNegativeInitialBalance() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(ID, new BigDecimal("-1"), "MAD"))
                .expectNoEvents()
                .expectException(BusinessRuleException.class);
    }

    @Test
    void creditsAccount() {
        fixture.given(CREATED, ACTIVATED)
                .when(new CreditAccountCommand(ID, THIRTY, "MAD"))
                .expectEvents(new AccountCreditedEvent(ID, THIRTY, "MAD"));
    }

    @Test
    void debitsAccount() {
        fixture.given(CREATED, ACTIVATED)
                .when(new DebitAccountCommand(ID, THIRTY, "MAD"))
                .expectEvents(new AccountDebitedEvent(ID, THIRTY, "MAD"));
    }

    @Test
    void rejectsDebitWhenBalanceIsTooLow() {
        fixture.given(CREATED, ACTIVATED, new AccountDebitedEvent(ID, new BigDecimal("80"), "MAD"))
                .when(new DebitAccountCommand(ID, THIRTY, "MAD"))
                .expectNoEvents()
                .expectException(BusinessRuleException.class);
    }

    @Test
    void rejectsOperationOnSuspendedAccount() {
        fixture.given(CREATED, ACTIVATED,
                        new AccountStatusUpdatedEvent(ID, AccountStatus.ACTIVATED, AccountStatus.SUSPENDED))
                .when(new CreditAccountCommand(ID, THIRTY, "MAD"))
                .expectNoEvents()
                .expectException(BusinessRuleException.class);
    }

    @Test
    void updatesStatus() {
        fixture.given(CREATED, ACTIVATED)
                .when(new UpdateAccountStatusCommand(ID, AccountStatus.SUSPENDED))
                .expectEvents(new AccountStatusUpdatedEvent(ID, AccountStatus.ACTIVATED, AccountStatus.SUSPENDED));
    }
}
