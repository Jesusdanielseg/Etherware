package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Pago;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepositorio extends JpaRepository<Pago, Integer> {

    Optional<Pago> findByIdPedido(Integer idPedido);
}
