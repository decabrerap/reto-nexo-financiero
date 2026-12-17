package com.reto.cuentas.repository;

import com.reto.cuentas.domain.ClienteReplica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteReplicaRepository extends JpaRepository<ClienteReplica, String> {
}
