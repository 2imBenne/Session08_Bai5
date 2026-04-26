package com.session08_bai5.controller;

import com.session08_bai5.dto.TourDto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tours")
public class TourController {

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("tour", new TourDto());
        return "create-tour";
    }

    @PostMapping("/create")
    public String createTour(@Valid @ModelAttribute("tour") TourDto tourDto, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "create-tour";
        }
        
        // Handle successful creation
        model.addAttribute("successMessage", "Tạo Tour " + tourDto.getTourCode() + " thành công!");
        return "create-tour";
    }
}
