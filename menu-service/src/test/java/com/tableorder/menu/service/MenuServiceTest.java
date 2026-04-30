package com.tableorder.menu.service;

import com.tableorder.menu.domain.Menu;
import com.tableorder.menu.dto.MenuCreateRequest;
import com.tableorder.menu.dto.MenuDto;
import com.tableorder.menu.exception.ResourceNotFoundException;
import com.tableorder.menu.repository.CategoryRepository;
import com.tableorder.menu.repository.MenuRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @InjectMocks
    private MenuService menuService;

    @Mock
    private MenuRepository menuRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Test
    @DisplayName("메뉴 생성 성공")
    void createMenu_success() {
        MenuCreateRequest request = MenuCreateRequest.builder()
                .name("김치찌개").price(9000).categoryId(1L).build();

        given(categoryRepository.existsById(1L)).willReturn(true);

        Menu saved = Menu.builder()
                .id(1L).storeId(1L).categoryId(1L)
                .name("김치찌개").price(9000).isActive(true).sortOrder(0).build();
        given(menuRepository.save(any(Menu.class))).willReturn(saved);

        MenuDto result = menuService.createMenu(1L, request);

        assertThat(result.getName()).isEqualTo("김치찌개");
        assertThat(result.getPrice()).isEqualTo(9000);
    }

    @Test
    @DisplayName("존재하지 않는 카테고리로 메뉴 생성 시 예외")
    void createMenu_categoryNotFound() {
        MenuCreateRequest request = MenuCreateRequest.builder()
                .name("김치찌개").price(9000).categoryId(999L).build();

        given(categoryRepository.existsById(999L)).willReturn(false);

        assertThatThrownBy(() -> menuService.createMenu(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("메뉴 삭제 시 소프트 삭제")
    void deleteMenu_softDelete() {
        Menu menu = Menu.builder()
                .id(1L).storeId(1L).name("김치찌개").isActive(true).build();

        given(menuRepository.findById(1L)).willReturn(Optional.of(menu));

        menuService.deleteMenu(1L, 1L);

        assertThat(menu.getIsActive()).isFalse();
    }
}
