package com.tableorder.auth.repository;

import com.tableorder.auth.domain.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    long countByStoreIdAndUsernameAndSuccessFalseAndAttemptedAtAfter(
            Long storeId, String username, LocalDateTime after);

    void deleteByStoreIdAndUsername(Long storeId, String username);
}
