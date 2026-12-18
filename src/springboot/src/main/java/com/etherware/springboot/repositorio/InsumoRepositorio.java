package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Insumo;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InsumoRepositorio extends JpaRepository<Insumo, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdInsumoNot(String nombre, Integer idInsumo);

    List<Insumo> findAllByOrderByNombreAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Insumo i where i.idInsumo = :id")
    Optional<Insumo> buscarParaActualizar(@Param("id") Integer id);
}
