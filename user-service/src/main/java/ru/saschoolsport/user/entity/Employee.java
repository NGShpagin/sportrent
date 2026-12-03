package ru.saschoolsport.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Employee {
    @Id
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, comment = "Ссылка на пользователя")
    @ToString.Exclude
    private User user;

    @Column(name = "work_email", comment = "Рабочая почта")
    private String workEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "position", length = 20, nullable = false, comment = "Должность сотрудника")
    private Position position = Position.MANAGER;

    @Column(name = "date_in", comment = "Дата трудоустройства")
    private LocalDate dateIn;

    @Column(name = "date_out", comment = "Дата увольнения")
    private LocalDate dateOut;
}
