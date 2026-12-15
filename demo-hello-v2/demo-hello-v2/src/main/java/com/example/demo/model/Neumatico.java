package com.example.demo.model;

import java.util.List;

public class Neumatico extends Repuesto {

    public static final List<String> RODADOS = List.of("Aro 14", "Aro 15", "Aro 16");

    private Boolean esRadial;
    private String rodado;

    public Neumatico(Long id, Boolean esOriginal, String descripcion, Integer anioModeloCompatible,
                     Double precio, Boolean esRadial, String rodado) {
        super(id, esOriginal, descripcion, anioModeloCompatible, precio);
        setEsRadial(esRadial);
        setRodado(rodado);
    }

    public Boolean getEsRadial() {
        return esRadial;
    }

    public void setEsRadial(Boolean esRadial) {
        if (esRadial == null) {
            throw new IllegalArgumentException("Debe indicar si el neumático es radial.");
        }
        this.esRadial = esRadial;
    }

    public String getRodado() {
        return rodado;
    }

    public void setRodado(String rodado) {
        if (rodado == null || !RODADOS.contains(rodado)) {
            throw new IllegalArgumentException("Rodado inválido. Opciones: " + RODADOS + ".");
        }
        this.rodado = rodado;
    }

    @Override
    public String getTipo() {
        return "Neumatico";
    }

    @Override
    public String getDetalle() {
        return rodado + (esRadial ? " (radial)" : " (no radial)");
    }
}
