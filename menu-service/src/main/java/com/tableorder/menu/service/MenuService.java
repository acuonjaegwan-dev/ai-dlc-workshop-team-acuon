package com.tableorder.menu.service;

import com.tableorder.menu.domain.Menu;
import com.tableorder.menu.dto.*;
import com.tableorder.menu.exception.ResourceNotFoundException;
import com.tableorder.menu.repository.CategoryRepository;
import com.tableorder.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MenuService {

    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<MenuDto> getMenus(Long storeId, Long categoryId) {
        List<Menu> menus;
        if (categoryId != null) {
            menus = menuRepository.findByStoreIdAndCategoryIdAndIsActiveTrueOrderBySortOrderAscCreatedAtAsc(storeId, categoryId);
        } else {
            menus = menuRepository.findByStoreIdAndIsActiveTrueOrderBySortOrderAscCreatedAtAsc(storeId);
        }
        return menus.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public MenuDto getMenu(Long storeId, Long menuId) {
        Menu menu = menuRepository.findById(menuId)
                .filter(m -> m.getStoreId().equals(storeId) && m.getIsActive())
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found"));
        return toDto(menu);
    }

    @Transactional
    public MenuDto createMenu(Long storeId, MenuCreateRequest request) {
        if (!categoryRepository.existsById(request.getCategoryId())) {
            throw new ResourceNotFoundException("Category not found");
        }

        Menu menu = Menu.builder()
                .storeId(storeId)
                .categoryId(request.getCategoryId())
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .build();

        Menu saved = menuRepository.save(menu);
        log.info("Menu created: storeId={}, menuId={}, name={}", storeId, saved.getId(), saved.getName());
        return toDto(saved);
    }

    @Transactional
    public MenuDto updateMenu(Long storeId, Long menuId, MenuUpdateRequest request) {
        Menu menu = menuRepository.findById(menuId)
                .filter(m -> m.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found"));

        menu.update(request.getName(), request.getPrice(), request.getDescription(), request.getCategoryId());
        log.info("Menu updated: storeId={}, menuId={}", storeId, menuId);
        return toDto(menu);
    }

    @Transactional
    public void deleteMenu(Long storeId, Long menuId) {
        Menu menu = menuRepository.findById(menuId)
                .filter(m -> m.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found"));

        menu.deactivate();
        log.info("Menu deactivated: storeId={}, menuId={}", storeId, menuId);
    }

    @Transactional
    public void updateMenuOrder(Long storeId, List<MenuSortRequest> sortRequests) {
        for (MenuSortRequest req : sortRequests) {
            menuRepository.findById(req.getMenuId())
                    .filter(m -> m.getStoreId().equals(storeId))
                    .ifPresent(m -> m.updateSortOrder(req.getSortOrder()));
        }
        log.info("Menu order updated: storeId={}, count={}", storeId, sortRequests.size());
    }

    @Transactional
    public MenuDto updateMenuImage(Long storeId, Long menuId, String imageUrl) {
        Menu menu = menuRepository.findById(menuId)
                .filter(m -> m.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found"));

        menu.updateImageUrl(imageUrl);
        return toDto(menu);
    }

    private MenuDto toDto(Menu menu) {
        return MenuDto.builder()
                .id(menu.getId())
                .storeId(menu.getStoreId())
                .categoryId(menu.getCategoryId())
                .name(menu.getName())
                .price(menu.getPrice())
                .description(menu.getDescription())
                .imageUrl(menu.getImageUrl())
                .sortOrder(menu.getSortOrder())
                .build();
    }
}
