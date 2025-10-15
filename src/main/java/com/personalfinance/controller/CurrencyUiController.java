package com.personalfinance.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CurrencyUiController {

    @GetMapping("/exchange")
    public String exchangePage(@RequestParam(value = "base", required = false, defaultValue = "USD") String base, Model model) {
        model.addAttribute("baseCurrency", base);
        return "exchange";
    }
}
