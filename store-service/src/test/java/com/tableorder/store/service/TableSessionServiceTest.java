package com.tableorder.store.service;

import com.tableorder.store.client.OrderServiceClient;
import com.tableorder.store.domain.SessionStatus;
import com.tableorder.store.domain.TableSession;
import com.tableorder.store.dto.SessionDto;
import com.tableorder.store.exception.ResourceNotFoundException;
import com.tableorder.store.exception.SessionOperationException;
import com.tableorder.store.repository.TableSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class TableSessionServiceTest {

    @InjectMocks
    private TableSessionService tableSessionService;

    @Mock
    private TableSessionRepository tableSessionRepository;

    @Mock
    private OrderServiceClient orderServiceClient;

    @Test
    @DisplayName("활성 세션이 없으면 새 세션을 생성한다")
    void startSession_createsNewSession() {
        given(tableSessionRepository.findByTableIdAndStatus(1L, SessionStatus.ACTIVE))
                .willReturn(Optional.empty());

        TableSession saved = TableSession.builder()
                .id(1L).storeId(1L).tableId(1L)
                .status(SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now())
                .build();
        given(tableSessionRepository.save(any(TableSession.class))).willReturn(saved);

        SessionDto result = tableSessionService.startSession(1L, 1L);

        assertThat(result.getStatus()).isEqualTo("ACTIVE");
        then(tableSessionRepository).should().save(any(TableSession.class));
    }

    @Test
    @DisplayName("이용 완료 시 세션 상태가 COMPLETED로 변경된다")
    void completeSession_success() {
        TableSession session = TableSession.builder()
                .id(1L).storeId(1L).tableId(1L)
                .status(SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now())
                .build();

        given(tableSessionRepository.findByTableIdAndStatus(1L, SessionStatus.ACTIVE))
                .willReturn(Optional.of(session));
        willDoNothing().given(orderServiceClient).archiveSessionOrders(1L, 1L, 1L);

        SessionDto result = tableSessionService.completeSession(1L, 1L);

        assertThat(result.getStatus()).isEqualTo("COMPLETED");
    }

    @Test
    @DisplayName("활성 세션이 없으면 이용 완료 시 예외 발생")
    void completeSession_noActiveSession() {
        given(tableSessionRepository.findByTableIdAndStatus(1L, SessionStatus.ACTIVE))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> tableSessionService.completeSession(1L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("주문 아카이빙 실패 시 세션 롤백")
    void completeSession_archiveFails_rollback() {
        TableSession session = TableSession.builder()
                .id(1L).storeId(1L).tableId(1L)
                .status(SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now())
                .build();

        given(tableSessionRepository.findByTableIdAndStatus(1L, SessionStatus.ACTIVE))
                .willReturn(Optional.of(session));
        willThrow(new RuntimeException("Archive failed"))
                .given(orderServiceClient).archiveSessionOrders(1L, 1L, 1L);

        assertThatThrownBy(() -> tableSessionService.completeSession(1L, 1L))
                .isInstanceOf(SessionOperationException.class);

        assertThat(session.isActive()).isTrue();
    }
}
