package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.EducationRequest;
import edu.iiitb.alumni.dto.EducationResponse;
import edu.iiitb.alumni.exception.ConflictException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.model.Alumni;
import edu.iiitb.alumni.model.AlumniEducation;
import edu.iiitb.alumni.repository.AlumniEducationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Add / update / delete the educational qualifications of the signed-in alumnus. */
@Service
public class EducationService {

    private final AlumniEducationRepository repository;
    private final CurrentAlumniResolver resolver;

    public EducationService(AlumniEducationRepository repository, CurrentAlumniResolver resolver) {
        this.repository = repository;
        this.resolver = resolver;
    }

    @Transactional(readOnly = true)
    public List<EducationResponse> list(String email) {
        Alumni alumni = resolver.resolve(email);
        return repository.findByAlumniIdOrderByPassingYearDesc(alumni.getId()).stream()
                .map(Mappers::toResponse).toList();
    }

    @Transactional
    public EducationResponse add(String email, EducationRequest request) {
        Alumni alumni = resolver.resolve(email);
        ValidationRules.checkEducationYears(request.joiningYear(), request.passingYear());
        ensureNoDuplicate(alumni.getId(), request, null);

        AlumniEducation education = new AlumniEducation();
        education.setAlumni(alumni);
        apply(education, request);
        return Mappers.toResponse(repository.save(education));
    }

    @Transactional
    public EducationResponse update(String email, Long id, EducationRequest request) {
        Alumni alumni = resolver.resolve(email);
        AlumniEducation education = find(alumni, id);
        ValidationRules.checkEducationYears(request.joiningYear(), request.passingYear());
        ensureNoDuplicate(alumni.getId(), request, id);

        apply(education, request);
        return Mappers.toResponse(repository.save(education));
    }

    @Transactional
    public void delete(String email, Long id) {
        Alumni alumni = resolver.resolve(email);
        repository.delete(find(alumni, id));
    }

    /** Scoped to the owner: another alumnus' record simply "does not exist" for this caller. */
    private AlumniEducation find(Alumni alumni, Long id) {
        return repository.findByIdAndAlumniId(id, alumni.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education record " + id + " was not found"));
    }

    private void ensureNoDuplicate(Long alumniId, EducationRequest r, Long excludeId) {
        boolean duplicate = repository.findByAlumniIdOrderByPassingYearDesc(alumniId).stream()
                .filter(e -> !e.getId().equals(excludeId))
                .anyMatch(e -> e.getDegree().equalsIgnoreCase(r.degree().trim())
                        && e.getCollegeName().equalsIgnoreCase(r.collegeName().trim())
                        && e.getPassingYear().equals(r.passingYear()));
        if (duplicate) {
            throw new ConflictException("This qualification is already in your profile");
        }
    }

    private void apply(AlumniEducation e, EducationRequest r) {
        e.setDegree(r.degree().trim());
        e.setCollegeName(r.collegeName().trim());
        e.setJoiningYear(r.joiningYear());
        e.setPassingYear(r.passingYear());
        e.setAddress(Mappers.clean(r.address()));
    }
}
