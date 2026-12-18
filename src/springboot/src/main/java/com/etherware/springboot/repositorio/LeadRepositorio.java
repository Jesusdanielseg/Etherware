package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Lead;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadRepositorio extends JpaRepository<Lead, Integer> {

    Optional<Lead> findByTelefono(String telefono);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdLeadNot(String telefono, Integer idLead);

    List<Lead> findAllByOrderByFechaCreacionDescIdLeadDesc();
}
