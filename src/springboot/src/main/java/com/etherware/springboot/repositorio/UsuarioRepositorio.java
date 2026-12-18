package com.etherware.springboot.repositorio;

import com.etherware.springboot.modelo.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Integer idUsuario);

    List<Usuario> findAllByOrderByIdUsuarioAsc();

    List<Usuario> findByIdRolAndActivoTrueOrderByNombreAsc(Integer idRol);

    Optional<Usuario> findFirstByIdRolAndActivoTrueOrderByIdUsuarioAsc(Integer idRol);

    long countByIdRolAndActivoTrue(Integer idRol);
}
