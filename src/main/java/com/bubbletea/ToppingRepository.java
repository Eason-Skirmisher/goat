package com.bubbletea;

import com.bubbletea.model.Topping;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ToppingRepository extends JpaRepository<Topping, String> {
}
