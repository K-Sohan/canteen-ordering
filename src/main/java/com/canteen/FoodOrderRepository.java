package com.canteen;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {
    List<FoodOrder> findAllByOrderByIdDesc();

    // Orders placed before this one that are not ready yet (used for the wait estimate)
    long countByIdLessThanAndStatusNot(Long id, String status);

    long countByStatusNot(String status);
}
