package jp.co.metateam.library.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import jp.co.metateam.library.constants.Constants;
import jp.co.metateam.library.model.Account;
import jp.co.metateam.library.model.SelectboxDto;
import jp.co.metateam.library.model.Stock;
import jp.co.metateam.library.repository.AccountRepository;
import jp.co.metateam.library.repository.StockRepository;
import jp.co.metateam.library.values.RentalStatus;

@Service
public class RentalQueryService {

    private final StockRepository stockRepository;
    private final AccountRepository accountRepository;

    public RentalQueryService(
            StockRepository stockRepository,
            AccountRepository accountRepository) {

        this.stockRepository = stockRepository;
        this.accountRepository = accountRepository;
    }

    public List<SelectboxDto> getEmployeeDropdown() {

        List<Account> accounts = accountRepository.findAll();

        List<SelectboxDto> result = new ArrayList<>();

        for (Account a : accounts) {

            SelectboxDto dto = new SelectboxDto();

            dto.setValue(a.getEmployeeId());
            dto.setLabel(a.getEmployeeId() + " / " + a.getName());

            result.add(dto);
        }

        return result;
    }

    public List<SelectboxDto> getStockDropdown() {

        List<Stock> stocks = stockRepository.findAllWithBookOrderByIdAsc();
        List<SelectboxDto> result = new ArrayList<>();

        for (Stock s : stocks) {

            String title = (s.getBookMst() != null)
                    ? s.getBookMst().getTitle()
                    : "タイトルなし";

            SelectboxDto dto = new SelectboxDto();
            dto.setValue(s.getId());
            dto.setLabel(s.getId() + " / " + title);

            result.add(dto);
        }

        return result;
    }

    public List<SelectboxDto> getRentalStatusDropdown() {

        List<SelectboxDto> result = new ArrayList<>();

        for (RentalStatus status : RentalStatus.values()) {

            SelectboxDto dto = new SelectboxDto();
            dto.setValue(String.valueOf(status.getValue()));
            dto.setLabel(status.getText());

            result.add(dto);
        }

        return result;
    }

    private String convertStatus(Integer status) {

        if (status == Constants.STOCK_AVAILABLE) {
            return "貸出可能";
        }

        if (status == Constants.STOCK_UNAVAILABLE) {
            return "貸出中";
        }

        return "不明";
    }
}