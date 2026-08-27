package com.educonnect.api.repository;

import com.educonnect.api.entity.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    @Query("""
            SELECT i
            FROM Inscripcion i
            JOIN FETCH i.estudiante
            JOIN FETCH i.curso
            WHERE i.curso.id = :cursoId
            """)
    List<Inscripcion> findByCursoIdWithDetails(@Param("cursoId") Long cursoId);
}
