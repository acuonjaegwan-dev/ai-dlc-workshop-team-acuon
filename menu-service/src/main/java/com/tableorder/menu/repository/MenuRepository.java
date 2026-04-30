package com.tableorder.menu.repository;

import com.tableorder.menu.domain.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    List<Menu> findByStoreIdAndIsActiveTrueOrderBySortOrderAscCreatedAtAsc(Long storeId);

    List<Menu> findByStoreIdAndCategoryIdAndIsActiveTrueOrderBySortOrderAscCreatedAtAsc(Long storeId, Long categoryId);

    boolean existsByCategoryId(Long categoryId);
}
