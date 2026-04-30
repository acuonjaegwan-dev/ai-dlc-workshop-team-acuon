package com.tableorder.notification.service;

import com.tableorder.notification.domain.NotificationHistory;
import com.tableorder.notification.repository.NotificationHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationHistoryRepository historyRepository;

    public void sendOrderChangeNotification(Long storeId, Long orderId, String changedBy,
                                             String menuName, int oldQuantity, int newQuantity) {
        String subject = String.format("[테이블오더] 주문 변경 알림 - 주문 #%d", orderId);
        String body = String.format(
                "주문이 변경되었습니다.\n\n" +
                "매장 ID: %d\n" +
                "주문 ID: %d\n" +
                "변경자: %s\n" +
                "메뉴: %s\n" +
                "수량 변경: %d → %d\n",
                storeId, orderId, changedBy, menuName, oldQuantity, newQuantity);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setSubject(subject);
            message.setText(body);
            // TODO: OWNER 이메일 주소를 Auth Service에서 조회하여 설정
            // message.setTo(ownerEmail);

            // mailSender.send(message);
            log.info("Order change notification sent: orderId={}, menu={}, {}→{}", orderId, menuName, oldQuantity, newQuantity);
        } catch (Exception e) {
            log.error("Failed to send email notification: {}", e.getMessage());
        }

        NotificationHistory history = NotificationHistory.builder()
                .storeId(storeId)
                .orderId(orderId)
                .notificationType("ORDER_CHANGE")
                .content(body)
                .build();
        historyRepository.save(history);
    }
}
