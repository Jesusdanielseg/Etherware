package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Ruta;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RutaRepositorio extends JpaRepository<Ruta, Integer> {

    List<Ruta> findAllByOrderByFechaDescIdRutaDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Ruta r where r.idRuta = :id")
    Optional<Ruta> buscarParaActualizar(@Param("id") Integer id);
}
