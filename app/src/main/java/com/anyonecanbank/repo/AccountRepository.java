package com.anyonecanbank.repo;
import com.anyonecanbank.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface AccountRepository extends JpaRepository<BankAccount,Long>{
 List<BankAccount> findByCustomerId(Long customerId);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from BankAccount a where a.id=:id") Optional<BankAccount> findLockedById(@Param("id") Long id);
}
