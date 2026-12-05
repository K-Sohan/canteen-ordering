package com.canteen;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final MenuItemRepository menu;
    public DataLoader(MenuItemRepository menu) { this.menu = menu; }

    @Override
    public void run(String... args) {
        if (menu.count() == 0) {
            menu.save(new MenuItem("Veg Biryani", 80));
            menu.save(new MenuItem("Masala Dosa", 50));
            menu.save(new MenuItem("Samosa (2 pcs)", 20));
            menu.save(new MenuItem("Veg Fried Rice", 70));
            menu.save(new MenuItem("Tea", 10));
            menu.save(new MenuItem("Cold Coffee", 40));
        }
    }
}
