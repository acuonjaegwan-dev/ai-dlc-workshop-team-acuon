package com.tableorder.auth.repository;

import com.tableorder.auth.domain.TableCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TableCredentialRepository extends JpaRepository<TableCredential, Long> {

    Optional<TableCredential> findByStoreIdAndTableId(Long storeId, Long tableId);
}
