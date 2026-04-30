package com.tableorder.store.service;

import com.tableorder.store.domain.StoreTable;
import com.tableorder.store.dto.TableCreateRequest;
import com.tableorder.store.dto.TableDto;
import com.tableorder.store.exception.DuplicateResourceException;
import com.tableorder.store.exception.ResourceNotFoundException;
import com.tableorder.store.repository.StoreTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TableService {

    private final StoreTableRepository storeTableRepository;

    @Transactional(readOnly = true)
    public List<TableDto> getTablesByStore(Long storeId) {
        return storeTableRepository.findByStoreIdAndIsActiveTrue(storeId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public TableDto createTable(Long storeId, TableCreateRequest request) {
        if (storeTableRepository.existsByStoreIdAndTableNumber(storeId, request.getTableNumber())) {
            throw new DuplicateResourceException("Table number already exists in this store");
        }

        StoreTable table = StoreTable.builder()
                .storeId(storeId)
                .tableNumber(request.getTableNumber())
                .build();

        StoreTable saved = storeTableRepository.save(table);
        log.info("Table created: storeId={}, tableNumber={}", storeId, request.getTableNumber());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public TableDto getTable(Long storeId, Long tableId) {
        StoreTable table = storeTableRepository.findById(tableId)
                .filter(t -> t.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        return toDto(table);
    }

    private TableDto toDto(StoreTable table) {
        return TableDto.builder()
                .id(table.getId())
                .storeId(table.getStoreId())
                .tableNumber(table.getTableNumber())
                .isActive(table.getIsActive())
                .createdAt(table.getCreatedAt())
                .build();
    }
}
