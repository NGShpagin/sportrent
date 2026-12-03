package ru.saschoolsport.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "balance_history")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BalanceHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "operation_id")
    private UUID operationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, comment = "Ссылка на пользователя")
    @ToString.Exclude
    private User user;

    @Column(name = "order_id", comment = "ID заказа, в рамках которого произошла транзакция")
    private UUID orderId;

    @Column(name = "change_balance_points", nullable = false, comment = "Сумма транзакции")
    private Integer changeBalancePoints;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10, comment = "Тип транзакции")
    private BalanceTransactionType type;

    @Column(name = "balance_after", nullable = false, comment = "Сумма баллов после транзакции")
    private Integer balanceAfter;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, comment = "Время совершения транзакции")
    private Instant createdAt;
}
