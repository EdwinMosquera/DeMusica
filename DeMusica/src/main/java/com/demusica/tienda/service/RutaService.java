package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Ruta;
import com.demusica.tienda.repository.RutaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Ruta — lógica de negocio */
@Service
public class RutaService {

    @Autowired
    private RutaRepository rutaRepository;

    /** Listar todos los registros */
    public List<Ruta> listarTodos() {
        return rutaRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Ruta> buscarPorId(Integer id) {
        return rutaRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Ruta guardar(Ruta entidad) {
        if (entidad.getRutaRut() != null) {
            String url = entidad.getRutaRut().trim();
            // Los nodos "carpeta" no tienen URL: se guarda NULL, no cadena vacia
            entidad.setRutaRut(url.isEmpty() ? null : url);
        }
        if (entidad.getRutaRut() != null) {
            Integer excluir = entidad.getIdRutasRut() != null ? entidad.getIdRutasRut() : -1;
            if (rutaRepository.existsByRutaRutIgnoreCaseAndIdRutasRutNot(entidad.getRutaRut(), excluir)) {
                throw new DuplicadoException("Ya existe una ruta con la URL '" + entidad.getRutaRut() + "'");
            }
        }
        return rutaRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        rutaRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return rutaRepository.existsById(id);
    }
}
