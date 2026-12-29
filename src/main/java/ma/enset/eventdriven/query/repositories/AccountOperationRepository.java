package ma.enset.eventdriven.query.repositories;

import ma.enset.eventdriven.query.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {

    List<AccountOperation> findByAccountIdOrderByIdAsc(String accountId);
}
