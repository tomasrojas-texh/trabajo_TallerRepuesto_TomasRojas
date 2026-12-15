package com.example.demo.repository;

import com.example.demo.exception.RepuestoException;
import com.example.demo.model.Repuesto;

import java.util.List;
import java.util.Optional;

public interface RepuestoRepository {

    Repuesto crear(Repuesto repuesto) throws RepuestoException;

    void actualizar(Repuesto repuesto) throws RepuestoException;

    void eliminarPorId(Long id) throws RepuestoException;

    List<Repuesto> listar() throws RepuestoException;

    Optional<Repuesto> mostrarPorId(Long id) throws RepuestoException;
}
