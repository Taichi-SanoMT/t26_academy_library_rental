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

        Stock stock = stockRepository.findById(dto.getStockId())
                .orElse(null);

        if (stock == null) {
            errors.add("stockId:在庫が存在しません");
        }

        // null対策込みで明確に弾く

        Integer status = dto.getRentalStatus();

        if (status == null
                || !(status.equals(Constants.RENTAL_STATUS_WAITING)
                        || status.equals(Constants.RENTAL_STATUS_RENTED))) {

            errors.add("rentalStatus:貸出ステータスは貸出待ちまたは貸出中のみ選択してください");
        }
        if (dto.getExpectedRentalOn() != null
                && dto.getExpectedReturnOn() != null
                && dto.getExpectedRentalOn().isAfter(dto.getExpectedReturnOn())) {

            errors.add("expectedReturnOn:返却予定日は貸出予定日より後にしてください");
        }

        if (dto.getExpectedRentalOn() != null
                && dto.getRentalStatus() != null
                && dto.getExpectedRentalOn().isAfter(today)
                && Constants.RENTAL_STATUS_RENTED.equals(dto.getRentalStatus())) {

            errors.add("expectedRentalOn:貸出中の場合は過去または現在の日付を入力してください");
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("|", errors));
        }

        if (stock.getStatus() != Constants.STOCK_AVAILABLE) {
            errors.add("stockId:在庫は利用不可です");
        }

        boolean existsOverlap = rentalManageRepository.existsByStockIdAndDateOverlap(
                dto.getStockId(),
                dto.getExpectedRentalOn(),
                dto.getExpectedReturnOn(),
                Constants.RENTAL_STATUS_WAITING,
                Constants.RENTAL_STATUS_RENTED);

        if (existsOverlap) {
            errors.add("expectedRentalOn:貸出期間が重複しています");
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("|", errors));
        }

        RentalManage rental = new RentalManage();

        rental.setStockId(dto.getStockId());
        rental.setEmployeeId(dto.getEmployeeId());
        rental.setExpectedRentalOn(dto.getExpectedRentalOn());
        rental.setExpectedReturnOn(dto.getExpectedReturnOn());
        rental.setRentalStatus(dto.getRentalStatus());

        Timestamp now = new Timestamp(System.currentTimeMillis());

        rental.setRentalAt(now);
        rental.setCreatedAt(now);
        rental.setUpdatedAt(now);

        rentalManageRepository.save(rental);

        stock.setStatus(Constants.STOCK_UNAVAILABLE);
        stockRepository.save(stock);
    }
}