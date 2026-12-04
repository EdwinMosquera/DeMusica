package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Empleado;
import com.demusica.tienda.repository.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Empleado — lógica de negocio */
@Service
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    /** Listar todos los registros */
    public List<Empleado> listarTodos() {
        return empleadoRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Empleado> buscarPorId(String id) {return empleadoRepository.findById(id);}

    /** Guardar o actualizar un registro */
    public Empleado guardar(Empleado entidad) {
        if (entidad.getPersona() != null && entidad.getDocumentoEmp() != null
                && empleadoRepository.existsByPersona_IdPersonaPersoAndDocumentoEmpNot(
                        entidad.getPersona().getIdPersonaPerso(), entidad.getDocumentoEmp())) {
            throw new DuplicadoException("Esa persona ya está registrada como empleado");
        }
        return empleadoRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(String id) {
        empleadoRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(String id) {
        return empleadoRepository.existsById(id);
    }

    @Transactional
    public void desactivar(String documento) {
        Optional<Empleado> empleado = buscarPorId(documento);
        Empleado e = empleado.get();
        e.setActivoEmp("0");
        empleadoRepository.save(e);
    }

    @Transactional
    public void activar(String documento) {
        Optional<Empleado> empleado = buscarPorId(documento);
        Empleado e = empleado.get();
        e.setActivoEmp("1");
        empleadoRepository.save(e);
    }
}
