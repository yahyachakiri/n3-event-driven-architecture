package ma.enset.eventdriven.query.repositories;

import ma.enset.eventdriven.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
