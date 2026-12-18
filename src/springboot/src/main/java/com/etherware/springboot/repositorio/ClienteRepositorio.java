package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Cliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepositorio extends JpaRepository<Cliente, Integer> {

    Optional<Cliente> findByTelefono(String telefono);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdClienteNot(String telefono, Integer idCliente);

    List<Cliente> findAllByOrderByNombreAsc();
}
