package jp.co.metateam.library.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Timestamp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.metateam.library.constants.Constants;

import jp.co.metateam.library.model.RentalManage;
import jp.co.metateam.library.model.RentalManageDto;
import jp.co.metateam.library.model.Stock;

import jp.co.metateam.library.repository.RentalManageRepository;
import jp.co.metateam.library.repository.StockRepository;
import jp.co.metateam.library.values.RentalStatus;

@Service
public class RentalManageService {

    private final StockRepository stockRepository;
    private final RentalManageRepository rentalManageRepository;

    @Autowired
    public RentalManageService(StockRepository stockRepository,
            RentalManageRepository rentalManageRepository) {
        this.stockRepository = stockRepository;
        this.rentalManageRepository = rentalManageRepository;
    }

    @Transactional
    public void rent(RentalManageDto dto) {

        List<String> errors = new ArrayList<>();
        LocalDate today = LocalDate.now();

        Stock stock = stockRepository.findById(dto.getStockId()).orElse(null);

        // 在庫存在チェック
        if (stock == null) {
            errors.add("stockId:在庫が存在しません");
        }

        Integer status = dto.getRentalStatus();

        if (status != null) {
            if (status.equals(RentalStatus.RETURNED.getValue())
                    || status.equals(RentalStatus.CANCELED.getValue())) {

                errors.add("rentalStatus:「返却済み」「キャンセル」は選択できません。");
            }
        }

        // 貸出日 > 返却日
        if (dto.getExpectedRentalOn() != null
                && dto.getExpectedReturnOn() != null
                && dto.getExpectedRentalOn().isAfter(dto.getExpectedReturnOn())) {

            errors.add("expectedReturnOn:返却予定日は貸出予定日より後にしてください");
        }

if (Constants.RENTAL_STATUS_RENTED.equals(status)
        && dto.getExpectedRentalOn() != null
        && dto.getExpectedRentalOn().isAfter(LocalDate.now())) {

            errors.add("expectedRentalOn:貸出予定日が未来の場合は貸出中を選択できません");
        }

        if (stock != null
                && stock.getStatus() != Constants.STOCK_AVAILABLE) {

            errors.add("stockId:在庫は利用不可です");
        }
        // 重複チェック（nullガード付き）
        if (dto.getExpectedRentalOn() != null
                && dto.getExpectedReturnOn() != null) {

            boolean existsOverlap = rentalManageRepository.existsByStockIdAndDateOverlap(
                    dto.getStockId(),
                    dto.getExpectedRentalOn(),
                    dto.getExpectedReturnOn(),
                    Constants.RENTAL_STATUS_WAITING,
                    Constants.RENTAL_STATUS_RENTED);

            if (existsOverlap) {
                errors.add("expectedRentalOn:貸出期間が重複しています");
            }
        }

        // 最後に1回だけまとめてthrow
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("|", errors));
        }

        RentalManage rental = new RentalManage();

        rental.setStockId(dto.getStockId());
        rental.setEmployeeId(dto.getEmployeeId());
        rental.setExpectedRentalOn(dto.getExpectedRentalOn());
        rental.setExpectedReturnOn(dto.getExpectedReturnOn());
        rental.setRentalStatus(status);

        Timestamp now = new Timestamp(System.currentTimeMillis());

        rental.setRentalAt(now);
        rental.setCreatedAt(now);
        rental.setUpdatedAt(now);

        rentalManageRepository.save(rental);
    }
}