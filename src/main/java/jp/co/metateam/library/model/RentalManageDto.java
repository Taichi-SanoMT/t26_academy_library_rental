package jp.co.metateam.library.model;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import java.sql.Date;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

@Getter
@Setter
public class RentalManageDto {

    private Long rentalId;

    @NotBlank(message = "社員番号は必須です")
    private String employeeId;

    @NotBlank(message = "在庫管理番号は必須です")
    private String stockId;

    @NotNull(message = "貸出ステータスは必須です")
    private Integer rentalStatus;

    @NotNull(message = "貸出予定日は必須項目です。")
    @DateTimeFormat(pattern = "yyyy/MM/dd")
    private LocalDate expectedRentalOn;

    @NotNull(message = "返却予定日は必須項目です。")
    @DateTimeFormat(pattern = "yyyy/MM/dd")
    private LocalDate expectedReturnOn;

    private Timestamp rentalAt;
    private Timestamp returnAt;
    private Timestamp cancelAt;
}