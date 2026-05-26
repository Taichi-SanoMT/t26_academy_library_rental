package jp.co.metateam.library.model;

import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "rental_manage")
@Getter
@Setter
public class RentalManage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "stock_id", length = 20, nullable = false)
    private String stockId;

    @Column(name = "employee_id", length = 50, nullable = false)
    private String employeeId;

    @Column(name = "status")
    private Integer rentalStatus;

    @Column(name = "expected_rental_on")
    private LocalDate expectedRentalOn;

    @Column(name = "expected_return_on")
    private LocalDate expectedReturnOn;

    @Column(name = "rentaled_at")
    private Timestamp rentalAt;

    @Column(name = "returned_at")
    private Timestamp returnAt;

    @Column(name = "canceled_at")
    private Timestamp cancelAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Timestamp updatedAt;
}