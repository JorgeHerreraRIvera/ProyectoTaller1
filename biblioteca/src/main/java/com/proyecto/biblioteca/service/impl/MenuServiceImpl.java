package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.model.MenuE;
import com.proyecto.biblioteca.model.RolMeE;
import com.proyecto.biblioteca.repository.MenuRepo;
import com.proyecto.biblioteca.repository.RolMeRepo;
import com.proyecto.biblioteca.service.IMenuService;

@Service
public class MenuServiceImpl implements IMenuService {

    private final RolMeRepo rolMeRepo;
    private final MenuRepo menuRepo;

    public MenuServiceImpl(
            RolMeRepo rolMeRepo,
            MenuRepo menuRepo) {

        this.rolMeRepo = rolMeRepo;
        this.menuRepo = menuRepo;
    }

    @Override
    public List<MenuE> obtenerMenusPorRol(Integer codr) {

        List<RolMeE> relaciones =
                rolMeRepo.findByCodr(codr);

        List<MenuE> menus = new ArrayList<>();

        for (RolMeE relacion : relaciones) {

            menuRepo.findById(relacion.getCodm())
                    .ifPresent(menus::add);
        }

        return menus;
    }
}