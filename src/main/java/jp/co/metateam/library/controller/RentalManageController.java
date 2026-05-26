package jp.co.metateam.library.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.imageio.plugins.tiff.FaxTIFFTagSet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ModelAttribute;

import jp.co.metateam.library.model.RentalManageDto;
import jp.co.metateam.library.service.RentalManageService;
import jp.co.metateam.library.service.RentalQueryService;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Controller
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

        @GetMapping("/rental/add")
        public String add(Model model) {

                model.addAttribute(
                                "rentalManageDto",
                                new RentalManageDto());

                setDropdown(model);

                return "/rental/add";
        }

        @PostMapping("/rental/add")
        public String add(
                        @Validated @ModelAttribute("rentalManageDto") RentalManageDto dto,
                        BindingResult bindingResult,
                        Model model) {

                if (bindingResult.hasErrors()) {
                        setDropdown(model);
                        return "/rental/add";
                }

                try {

                        rentalManageService.rent(dto);

                        return "redirect:/rental/index";

                } catch (IllegalArgumentException e) {

                        log.warn("貸出登録エラー : {}", e.getMessage());

                        for (String msg : e.getMessage().split("\\|")) {

                                if (!msg.contains(":")) {
                                        continue;
                                }

                                String[] parts = msg.split(":", 2);

                                bindingResult.rejectValue(parts[0], "", parts[1]);
                        }
                        setDropdown(model);
                        return "/rental/add";
                }
        }

        private void handleDateFormatError(BindingResult bindingResult) {

                for (FieldError error : bindingResult.getFieldErrors()) {

                        if ("typeMismatch".equals(error.getCode())) {

                                if ("expectedRentalOn".equals(error.getField())) {
                                        bindingResult.rejectValue(
                                                        "expectedRentalOn",
                                                        "",
                                                        "貸出予定日は yyyy/MM/dd の形式で入力してください。");
                                }

                                if ("expectedReturnOn".equals(error.getField())) {
                                        bindingResult.rejectValue(
                                                        "expectedReturnOn",
                                                        "",
                                                        "返却予定日は yyyy/MM/dd の形式で入力してください。");
                                }
                        }
                }
        }

        private void setDropdown(Model model) {

                model.addAttribute(
                                "accounts",
                                rentalQueryService.getEmployeeDropdown());

                model.addAttribute(
                                "stockList",
                                rentalQueryService.getStockDropdown());

                model.addAttribute(
                                "rentalStatus",
                                rentalQueryService.getRentalStatusDropdown());
        }
}