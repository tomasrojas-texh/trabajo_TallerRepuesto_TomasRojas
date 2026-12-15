package com.example.demo.repository;

import com.example.demo.dao.RepuestoDAO;
import com.example.demo.exception.RepuestoException;
import com.example.demo.model.Repuesto;

import java.util.List;
import java.util.Optional;

public class RepuestoRepositoryImpl implements RepuestoRepository {

    private final RepuestoDAO dao;

    public RepuestoRepositoryImpl(RepuestoDAO dao) {
        this.dao = dao;
    }

    @Override
    public Repuesto crear(Repuesto repuesto) throws RepuestoException {
        if (repuesto == null) {
            throw new RepuestoException("El repuesto no puede ser nulo.");
        }
        return dao.insertar(repuesto);
    }

    @Override
    public void actualizar(Repuesto repuesto) throws RepuestoException {
        if (repuesto == null || repuesto.getId() == null) {
            throw new RepuestoException("Para actualizar se necesita un repuesto con ID.");
        }
        if (!dao.actualizar(repuesto)) {
            throw new RepuestoException("No existe un repuesto con ID " + repuesto.getId() + ".");
        }
    }

    @Override
    public void eliminarPorId(Long id) throws RepuestoException {
        if (id == null) {
            throw new RepuestoException("Debe indicar el ID a eliminar.");
        }
        if (!dao.eliminar(id)) {
            throw new RepuestoException("No existe un repuesto con ID " + id + ".");
        }
    }

    @Override
    public List<Repuesto> listar() throws RepuestoException {
        return dao.listar();
    }

    @Override
    public Optional<Repuesto> mostrarPorId(Long id) throws RepuestoException {
        if (id == null) {
            throw new RepuestoException("Debe indicar el ID a buscar.");
        }
        return dao.buscarPorId(id);
    }
}
