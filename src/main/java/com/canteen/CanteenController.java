package com.canteen;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class CanteenController {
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
                total += qty * m.getPrice();                    // auto-calculated bill
                if (items.length() > 0) items.append(", ");
                items.append(m.getName()).append(" x").append(qty);
            }
        }
        if (total == 0) return "redirect:/";
        orderRepo.save(new FoodOrder(customerName, items.toString(), total));
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderRepo.findAllByOrderByIdDesc());
        return "orders";
    }

    @PostMapping("/orders/{id}/next")
    public String next(@PathVariable Long id) {
        orderRepo.findById(id).ifPresent(o -> { o.advanceStatus(); orderRepo.save(o); });
        return "redirect:/orders";
    }
}
