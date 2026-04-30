package com.tableorder.store.repository;

import com.tableorder.store.domain.SessionStatus;
import com.tableorder.store.domain.TableSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TableSessionRepository extends JpaRepository<TableSession, Long> {

    Optional<TableSession> findByTableIdAndStatus(Long tableId, SessionStatus status);

    Optional<TableSession> findBySessionToken(String sessionToken);
}
