package com.example.yaho.application.menu;

import com.example.yaho.entity.menu.MenuOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuOptionRepository extends JpaRepository<MenuOption, Long > {
}
