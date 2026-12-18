package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.MovimientoInventario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimientoInventarioRepositorio
        extends JpaRepository<MovimientoInventario, Integer> {

    List<MovimientoInventario> findTop200ByOrderByFechaDescIdMovimientoDesc();

    @Query("select distinct m.idProducto from MovimientoInventario m "
            + "where m.idProducto is not null and m.fecha >= :inicio and m.fecha < :fin")
    List<Integer> idsProductosConMovimiento(@Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("select distinct m.idInsumo from MovimientoInventario m "
            + "where m.idInsumo is not null and m.fecha >= :inicio and m.fecha < :fin")
    List<Integer> idsInsumosConMovimiento(@Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}
