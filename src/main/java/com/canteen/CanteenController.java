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
    private static final int MAX_QTY_PER_ITEM = 20;
    private static final int MAX_NAME_LENGTH = 40;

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
        String name = customerName.trim();
        if (name.isEmpty()) return "redirect:/";
        if (name.length() > MAX_NAME_LENGTH) name = name.substring(0, MAX_NAME_LENGTH);

        double total = 0;
        StringBuilder items = new StringBuilder();
        for (MenuItem m : menuRepo.findAll()) {
            if (!m.isAvailable()) continue;
            int qty = 0;
            try { qty = Integer.parseInt(params.getOrDefault("qty_" + m.getId(), "0")); }
            catch (NumberFormatException ignored) {}
            qty = Math.min(Math.max(qty, 0), MAX_QTY_PER_ITEM);
            if (qty > 0) {
                total += qty * m.getPrice();
                if (items.length() > 0) items.append(", ");
                items.append(m.getName()).append(" x").append(qty);
            }
        }
        if (total == 0) return "redirect:/";
        FoodOrder saved = orderRepo.save(new FoodOrder(name, items.toString(), total));
        return "redirect:/track/" + saved.getId();
    }

    @GetMapping("/track")
    public String lookup(@RequestParam(required = false) String id) {
        if (id == null) return "redirect:/";
        String digits = id.replaceAll("[^0-9]", "");
        if (digits.isEmpty() || digits.length() > 9) return "redirect:/";
        return "redirect:/track/" + digits;
    }

    @GetMapping("/track/{id}")
    public String track(@PathVariable String id, Model model) {
        Optional<FoodOrder> found = Optional.empty();
        try { found = orderRepo.findById(Long.parseLong(id)); }
        catch (NumberFormatException ignored) {}
        model.addAttribute("order", found.orElse(null));
        model.addAttribute("searchedId", id);
        if (found.isPresent()) {
            long ahead = orderRepo.countByIdLessThanAndStatusNot(found.get().getId(), "READY");
            model.addAttribute("waitMinutes", (ahead + 1) * MINUTES_PER_ORDER);
            model.addAttribute("ahead", ahead);
        }
        return "track";
    }
}
