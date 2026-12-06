package com.canteen;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Staff side: login, manage order status, manage menu. Protected by AdminInterceptor. */
@Controller
public class AdminController {
    private final MenuItemRepository menuRepo;
    private final FoodOrderRepository orderRepo;

    @Value("${admin.password}")
    private String adminPassword;

    public AdminController(MenuItemRepository menuRepo, FoodOrderRepository orderRepo) {
        this.menuRepo = menuRepo;
        this.orderRepo = orderRepo;
    }

    @GetMapping("/admin/login")
    public String loginPage() { return "admin-login"; }

    @PostMapping("/admin/login")
    public String login(@RequestParam String password, HttpSession session, Model model) {
        if (adminPassword.equals(password)) {
            session.setAttribute("admin", true);
            return "redirect:/admin";
        }
        model.addAttribute("error", true);
        return "admin-login";
    }

    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        List<FoodOrder> orders = orderRepo.findAllByOrderByIdDesc();
        double revenue = orders.stream().mapToDouble(FoodOrder::getTotal).sum();
        model.addAttribute("orders", orders);
        model.addAttribute("orderCount", orders.size());
        model.addAttribute("pendingCount", orderRepo.countByStatusNot("READY"));
        model.addAttribute("revenue", revenue);
        return "admin";
    }

    @PostMapping("/admin/orders/{id}/next")
    public String next(@PathVariable Long id) {
        orderRepo.findById(id).ifPresent(o -> { o.advanceStatus(); orderRepo.save(o); });
        return "redirect:/admin";
    }

    @GetMapping("/admin/menu")
    public String menuPage(Model model) {
        model.addAttribute("menu", menuRepo.findAll());
        return "admin-menu";
    }

    @PostMapping("/admin/menu")
    public String addItem(@RequestParam String name, @RequestParam double price) {
        String clean = name.trim();
        if (!clean.isEmpty() && clean.length() <= 40 && price > 0 && price <= 5000) {
            menuRepo.save(new MenuItem(clean, price));
        }
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/{id}/toggle")
    public String toggle(@PathVariable Long id) {
        menuRepo.findById(id).ifPresent(m -> { m.setAvailable(!m.isAvailable()); menuRepo.save(m); });
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/{id}/delete")
    public String deleteItem(@PathVariable Long id) {
        menuRepo.deleteById(id);
        return "redirect:/admin/menu";
    }
}
