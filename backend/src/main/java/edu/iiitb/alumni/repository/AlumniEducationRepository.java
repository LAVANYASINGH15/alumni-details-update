package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.model.AlumniEducation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlumniEducationRepository extends JpaRepository<AlumniEducation, Long> {
    List<AlumniEducation> findByAlumniIdOrderByPassingYearDesc(Long alumniId);

    /** Scoped lookup: guarantees the record belongs to the given alumnus. */
    Optional<AlumniEducation> findByIdAndAlumniId(Long id, Long alumniId);
}
