package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.model.Alumni;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AlumniRepository extends JpaRepository<Alumni, Long> {
    Optional<Alumni> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("select a from Alumni a join fetch a.student s order by s.firstName, s.lastName")
    List<Alumni> findAllWithStudent();
}
