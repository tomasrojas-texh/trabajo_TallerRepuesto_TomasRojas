package com.example.demo.model;

import java.util.List;

public class Filtro extends Repuesto {

    public static final List<String> TIPOS_FILTRO = List.of("Aceite", "Aire", "Combustible");

    private Boolean esReutilizable;
    private String tipoFiltro;

    public Filtro(Long id, Boolean esOriginal, String descripcion, Integer anioModeloCompatible,
                  Double precio, Boolean esReutilizable, String tipoFiltro) {
        super(id, esOriginal, descripcion, anioModeloCompatible, precio);
        setEsReutilizable(esReutilizable);
        setTipoFiltro(tipoFiltro);
    }

    public Boolean getEsReutilizable() {
        return esReutilizable;
    }

    public void setEsReutilizable(Boolean esReutilizable) {
        if (esReutilizable == null) {
            throw new IllegalArgumentException("Debe indicar si el filtro es reutilizable.");
        }
        this.esReutilizable = esReutilizable;
    }

    public String getTipoFiltro() {
        return tipoFiltro;
    }

    public void setTipoFiltro(String tipoFiltro) {
        if (tipoFiltro == null || !TIPOS_FILTRO.contains(tipoFiltro)) {
            throw new IllegalArgumentException("Tipo de filtro inválido. Opciones: " + TIPOS_FILTRO + ".");
        }
        this.tipoFiltro = tipoFiltro;
    }

    @Override
    public String getTipo() {
        return "Filtro";
    }

    @Override
    public String getDetalle() {
        return tipoFiltro + (esReutilizable ? " (reutilizable)" : " (no reutilizable)");
    }
}
