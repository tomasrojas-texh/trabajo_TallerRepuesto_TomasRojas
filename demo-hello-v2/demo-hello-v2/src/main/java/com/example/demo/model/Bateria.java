package com.example.demo.model;

public class Bateria extends Repuesto {

    public static final int LARGO_MAX_MARCA = 50;
    public static final int VOLTAJE_MIN = 6;
    public static final int VOLTAJE_MAX = 48;
    public static final double CAPACIDAD_MAX = 500.0;

    private String marca;
    private Boolean esSellada;
    private Integer voltaje;
    private Double capacidadAh;

    public Bateria(Long id, Boolean esOriginal, String descripcion, Integer anioModeloCompatible,
                   Double precio, String marca, Boolean esSellada, Integer voltaje, Double capacidadAh) {
        super(id, esOriginal, descripcion, anioModeloCompatible, precio);
        setMarca(marca);
        setEsSellada(esSellada);
        setVoltaje(voltaje);
        setCapacidadAh(capacidadAh);
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca de la batería no puede estar vacía.");
        }
        if (marca.trim().length() > LARGO_MAX_MARCA) {
            throw new IllegalArgumentException(
                    "La marca no puede superar los " + LARGO_MAX_MARCA + " caracteres.");
        }
        this.marca = marca.trim();
    }

    public Boolean getEsSellada() {
        return esSellada;
    }

    public void setEsSellada(Boolean esSellada) {
        if (esSellada == null) {
            throw new IllegalArgumentException("Debe indicar si la batería es sellada.");
        }
        this.esSellada = esSellada;
    }

    public Integer getVoltaje() {
        return voltaje;
    }

    public void setVoltaje(Integer voltaje) {
        if (voltaje == null || voltaje < VOLTAJE_MIN || voltaje > VOLTAJE_MAX) {
            throw new IllegalArgumentException(
                    "El voltaje debe ser un entero entre " + VOLTAJE_MIN + " y " + VOLTAJE_MAX + " V.");
        }
        this.voltaje = voltaje;
    }

    public Double getCapacidadAh() {
        return capacidadAh;
    }

    public void setCapacidadAh(Double capacidadAh) {
        if (capacidadAh == null || capacidadAh.isNaN() || capacidadAh.isInfinite()
                || capacidadAh <= 0 || capacidadAh > CAPACIDAD_MAX) {
            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor que 0 y hasta " + CAPACIDAD_MAX + " Ah.");
        }
        this.capacidadAh = capacidadAh;
    }

    @Override
    public String getTipo() {
        return "Bateria";
    }

    @Override
    public String getDetalle() {
        return marca + " " + voltaje + "V " + String.format("%.1f", capacidadAh) + "Ah"
                + (esSellada ? " (sellada)" : " (con mantención)");
    }
}
