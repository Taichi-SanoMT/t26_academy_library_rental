package jp.co.metateam.library.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.co.metateam.library.model.RentalManage;

public interface RentalManageRepository extends JpaRepository<RentalManage, Long> {

   @Query("""
             SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
             FROM RentalManage r
             WHERE r.stockId = :stockId
             AND r.rentalStatus IN (:waitingStatus, :rentedStatus)
             AND NOT (
                 :returnDate < r.expectedRentalOn OR
                 :loanDate > r.expectedReturnOn
             )
         """)
   boolean existsByStockIdAndDateOverlap(
         String stockId,
         LocalDate loanDate,
         LocalDate returnDate,
         Integer waitingStatus,
         Integer rentedStatus);
}