package com.example.demo.dao;

import com.example.demo.exception.RepuestoException;
import com.example.demo.model.Repuesto;

import java.util.List;
import java.util.Optional;

public interface RepuestoDAO {

    Repuesto insertar(Repuesto repuesto) throws RepuestoException;

    boolean actualizar(Repuesto repuesto) throws RepuestoException;

    boolean eliminar(Long id) throws RepuestoException;

    List<Repuesto> listar() throws RepuestoException;

    Optional<Repuesto> buscarPorId(Long id) throws RepuestoException;
}
