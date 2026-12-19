package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.model.MeProE;
import com.proyecto.biblioteca.model.ProcesoE;
import com.proyecto.biblioteca.repository.MeProRepo;
import com.proyecto.biblioteca.repository.ProcesoRepo;
import com.proyecto.biblioteca.service.IProcesoService;

@Service
public class ProcesoServiceImpl
        implements IProcesoService {

    private final MeProRepo meProRepo;
    private final ProcesoRepo procesoRepo;

    public ProcesoServiceImpl(
            MeProRepo meProRepo,
            ProcesoRepo procesoRepo) {

        this.meProRepo = meProRepo;
        this.procesoRepo = procesoRepo;
    }

    @Override
    public List<ProcesoE> obtenerProcesosPorMenu(
            Integer codm) {

        List<MeProE> relaciones =
                meProRepo.findByCodm(codm);

        List<ProcesoE> procesos =
                new ArrayList<>();

        for (MeProE relacion : relaciones) {

        	procesoRepo.findById(relacion.getCodp())
            .filter(proceso -> Integer.valueOf(1)
                    .equals(proceso.getEstado()))
            .ifPresent(procesos::add);
        }

        return procesos;
    }
}