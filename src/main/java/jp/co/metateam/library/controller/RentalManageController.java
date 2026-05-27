package jp.co.metateam.library.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jp.co.metateam.library.model.RentalManageDto;
import jp.co.metateam.library.service.RentalManageService;
import jp.co.metateam.library.service.RentalQueryService;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Controller
@RequestMapping("/rental")
public class RentalManageController {

    private final RentalManageService rentalManageService;
    private final RentalQueryService rentalQueryService;

    @Autowired
    public RentalManageController(
            RentalManageService rentalManageService,
            RentalQueryService rentalQueryService) {
        this.rentalManageService = rentalManageService;
        this.rentalQueryService = rentalQueryService;
    }

    // =========================
    // 画面表示
    // =========================
    @GetMapping("/index")
    public String index() {
        return "rental/index";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        prepareForm(model);
        model.addAttribute("rentalManageDto", new RentalManageDto());
        return "rental/add";
    }
    // =========================
    // 登録処理
    // =========================
    @PostMapping("/add")
    public String add(
            @Validated @ModelAttribute("rentalManageDto") RentalManageDto dto,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            prepareForm(model);
            return "rental/add";
        }

        try {
            rentalManageService.rent(dto);
            return "redirect:/rental/index";

        } catch (IllegalArgumentException e) {
            handleServiceError(e, bindingResult);
            prepareForm(model);
            return "rental/add";
        }
    }
    // =========================
    // 画面共通データ
    // =========================
    private void prepareForm(Model model) {
        model.addAttribute("accounts", rentalQueryService.getEmployeeDropdown());
        model.addAttribute("stockList", rentalQueryService.getStockDropdown());
        model.addAttribute("rentalStatus", rentalQueryService.getRentalStatusDropdown());
    }
    // =========================
    // エラーハンドリング
    // =========================
    private void handleServiceError(IllegalArgumentException e, BindingResult bindingResult) {
        log.warn("貸出登録エラー: {}", e.getMessage());

        for (String msg : e.getMessage().split("\\|")) {
            if (!msg.contains(":")) continue;

            String[] parts = msg.split(":", 2);
            bindingResult.rejectValue(parts[0], "", parts[1]);
        }
    }
}