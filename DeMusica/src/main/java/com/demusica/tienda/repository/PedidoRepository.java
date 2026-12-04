package com.demusica.tienda.repository;

import com.demusica.tienda.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Repositorio JPA para la entidad Pedido */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findAllByOrderByFechaPedDesc();
    List<Pedido> findByCliente_DocumentoCliOrderByFechaPedDesc(String documentoCli);
}
