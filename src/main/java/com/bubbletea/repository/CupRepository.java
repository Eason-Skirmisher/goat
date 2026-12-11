package com.bubbletea.repository;

import com.bubbletea.model.Cup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CupRepository extends JpaRepository<Cup, Long> {
}
