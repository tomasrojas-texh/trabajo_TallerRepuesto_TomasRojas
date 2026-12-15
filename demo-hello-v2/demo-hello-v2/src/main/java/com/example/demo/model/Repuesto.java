package com.example.demo.model;

import java.time.Year;

public abstract class Repuesto {

    public static final int ANIO_MINIMO = 1950;
    public static final int LARGO_MAX_DESCRIPCION = 200;

    private Long id;
    private Boolean esOriginal;
    private String descripcion;
    private Integer anioModeloCompatible;
    private Double precio;

    protected Repuesto(Long id, Boolean esOriginal, String descripcion,
                       Integer anioModeloCompatible, Double precio) {
        if (id != null) {
            setId(id);
        }
        setEsOriginal(esOriginal);
        setDescripcion(descripcion);
        setAnioModeloCompatible(anioModeloCompatible);
        setPrecio(precio);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un número positivo.");
        }
        this.id = id;
    }

    public Boolean getEsOriginal() {
        return esOriginal;
    }

    public void setEsOriginal(Boolean esOriginal) {
        if (esOriginal == null) {
            throw new IllegalArgumentException("Debe indicar si el repuesto es original.");
        }
        this.esOriginal = esOriginal;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        if (descripcion.trim().length() > LARGO_MAX_DESCRIPCION) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar los " + LARGO_MAX_DESCRIPCION + " caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public Integer getAnioModeloCompatible() {
        return anioModeloCompatible;
    }

    public void setAnioModeloCompatible(Integer anio) {
        int maximo = Year.now().getValue() + 1;
        if (anio == null || anio < ANIO_MINIMO || anio > maximo) {
            throw new IllegalArgumentException(
                    "El año del modelo compatible debe estar entre " + ANIO_MINIMO + " y " + maximo + ".");
        }
        this.anioModeloCompatible = anio;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        if (precio == null || precio.isNaN() || precio.isInfinite() || precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser un número mayor que 0.");
        }
        this.precio = precio;
    }

    /** Nombre del tipo ("Filtro" o "Neumatico"). */
    public abstract String getTipo();

    /** Resumen de los atributos propios de la subclase, para mostrar en la tabla. */
    public abstract String getDetalle();
}
