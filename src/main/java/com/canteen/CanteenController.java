package com.canteen;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/** Customer side: browse menu, place an order, track only your own order. */
@Controller
public class CanteenController {
    private static final int MINUTES_PER_ORDER = 3;

    private final MenuItemRepository menuRepo;
    private final FoodOrderRepository orderRepo;

    public CanteenController(MenuItemRepository menuRepo, FoodOrderRepository orderRepo) {
        this.menuRepo = menuRepo;
        this.orderRepo = orderRepo;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("menu", menuRepo.findAll());
        return "index";
    }

    @PostMapping("/order")
    public String placeOrder(@RequestParam String customerName,
                             @RequestParam Map<String, String> params) {
        double total = 0;
        StringBuilder items = new StringBuilder();
        for (MenuItem m : menuRepo.findAll()) {
            int qty = 0;
            try { qty = Integer.parseInt(params.getOrDefault("qty_" + m.getId(), "0")); }
            catch (NumberFormatException ignored) {}
            if (qty > 0) {
                total += qty * m.getPrice();
                if (items.length() > 0) items.append(", ");
                items.append(m.getName()).append(" x").append(qty);
            }
        }
        if (total == 0) return "redirect:/";
        FoodOrder saved = orderRepo.save(new FoodOrder(customerName.trim(), items.toString(), total));
        return "redirect:/track/" + saved.getId();
    }

    @GetMapping("/track")
    public String lookup(@RequestParam(required = false) Long id) {
        return id == null ? "redirect:/" : "redirect:/track/" + id;
    }

    @GetMapping("/track/{id}")
    public String track(@PathVariable Long id, Model model) {
        Optional<FoodOrder> found = orderRepo.findById(id);
        model.addAttribute("order", found.orElse(null));
        model.addAttribute("searchedId", id);
        if (found.isPresent()) {
            long ahead = orderRepo.countByIdLessThanAndStatusNot(id, "READY");
            model.addAttribute("waitMinutes", (ahead + 1) * MINUTES_PER_ORDER);
            model.addAttribute("ahead", ahead);
        }
        return "track";
    }
}
