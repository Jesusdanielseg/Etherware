package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.DetallePedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepositorio extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido> findByIdPedidoOrderByIdDetalleAsc(Integer idPedido);
}
