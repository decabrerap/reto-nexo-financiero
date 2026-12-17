package com.reto.cuentas.repository;

import com.reto.cuentas.domain.Movimiento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    @EntityGraph(attributePaths = "cuenta")
    @Query("select m from Movimiento m order by m.id")
    List<Movimiento> findAllConCuenta();

    @EntityGraph(attributePaths = "cuenta")
    List<Movimiento> findByCuentaNumeroCuentaOrderByIdAsc(String numeroCuenta);

    @EntityGraph(attributePaths = "cuenta")
    Optional<Movimiento> findWithCuentaById(Long id);

    @Query("select m.cuenta.numeroCuenta from Movimiento m where m.id = :id")
    Optional<String> findNumeroCuentaByMovimientoId(@Param("id") Long id);

    Optional<Movimiento> findTopByCuentaIdOrderByIdDesc(Long cuentaId);

    boolean existsByCuentaId(Long cuentaId);

    /** F4: movimientos de todas las cuentas de un cliente dentro de [desde, hasta). */
    @EntityGraph(attributePaths = "cuenta")
    @Query("""
            select m from Movimiento m
            where m.cuenta.clienteId = :clienteId
              and m.fecha >= :desde and m.fecha < :hasta
            order by m.fecha desc, m.id desc
            """)
    List<Movimiento> findReporte(@Param("clienteId") String clienteId,
                                 @Param("desde") LocalDateTime desde,
                                 @Param("hasta") LocalDateTime hasta);
}
