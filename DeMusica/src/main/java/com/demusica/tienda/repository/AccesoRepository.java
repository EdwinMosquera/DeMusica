package com.demusica.tienda.repository;

import com.demusica.tienda.model.Acceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Repositorio JPA para la entidad Acceso */
@Repository
public interface AccesoRepository extends JpaRepository<Acceso, Integer> {

    /** Ya existe un acceso para ese perfil y esa ruta? */
    boolean existsByPerfil_IdPerfilPerAndRuta_IdRutasRutAndIdAccesoAccNot(
            Integer idPerfil, Integer idRuta, Integer excluirId);

    /**
     * Accesos configurados para los perfiles de un rol sobre una ruta del menu.
     * Un rol puede tener varios perfiles: se devuelven todos y el permiso se
     * concede si alguno lo otorga.
     */
    @Query("""
           SELECT a FROM Acceso a
            WHERE UPPER(TRIM(a.perfil.rol.nombreRol)) = UPPER(TRIM(:rol))
              AND UPPER(TRIM(a.ruta.rutaRut))         = UPPER(TRIM(:ruta))
           """)
    List<Acceso> buscarPorRolYRuta(@Param("rol") String rol, @Param("ruta") String ruta);
}
