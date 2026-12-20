package com.anyonecanbank.repo;
import com.anyonecanbank.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LedgerRepository extends JpaRepository<LedgerEntry,Long>{List<LedgerEntry> findByAccountCustomerIdOrderByCreatedAtDesc(Long customerId);}
