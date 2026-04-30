package com.tableorder.store.repository;

import com.tableorder.store.domain.StoreTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StoreTableRepository extends JpaRepository<StoreTable, Long> {

    List<StoreTable> findByStoreIdAndIsActiveTrue(Long storeId);

    Optional<StoreTable> findByStoreIdAndTableNumber(Long storeId, Integer tableNumber);

    boolean existsByStoreIdAndTableNumber(Long storeId, Integer tableNumber);
}
