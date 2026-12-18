package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepositorio extends JpaRepository<Rol, Integer> {
}
