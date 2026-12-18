package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Entrega;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EntregaRepositorio extends JpaRepository<Entrega, Integer> {

    Optional<Entrega> findByIdPedido(Integer idPedido);

    List<Entrega> findByIdRepartidorOrderByEstadoAscFechaAsignacionDesc(Integer idRepartidor);

    List<Entrega> findByIdRutaOrderByOrdenVisitaAsc(Integer idRuta);

    List<Entrega> findByEstadoAndIdRutaIsNullOrderByFechaAsignacionAsc(String estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Entrega e where e.idEntrega = :id")
    Optional<Entrega> buscarParaActualizar(@Param("id") Integer id);
}
