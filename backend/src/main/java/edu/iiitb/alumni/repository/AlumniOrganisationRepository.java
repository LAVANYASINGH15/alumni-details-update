package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.model.AlumniOrganisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlumniOrganisationRepository extends JpaRepository<AlumniOrganisation, Long> {

    @Query("select ao from AlumniOrganisation ao join fetch ao.organisation "
            + "where ao.alumni.id = :alumniId order by ao.joiningDate desc")
    List<AlumniOrganisation> findByAlumniIdWithOrganisation(@Param("alumniId") Long alumniId);

    Optional<AlumniOrganisation> findByIdAndAlumniId(Long id, Long alumniId);

    long countByOrganisationId(Long organisationId);
}
