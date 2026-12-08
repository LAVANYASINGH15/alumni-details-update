package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.AlumniProfileResponse;
import edu.iiitb.alumni.dto.AlumniSummaryResponse;
import edu.iiitb.alumni.dto.ContactUpdateRequest;
import edu.iiitb.alumni.dto.CreateAlumniRequest;
import edu.iiitb.alumni.exception.ConflictException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.model.Alumni;
import edu.iiitb.alumni.model.AppUser;
import edu.iiitb.alumni.model.Role;
import edu.iiitb.alumni.model.Student;
import edu.iiitb.alumni.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Profile read, contact update (alumnus) and registration / listing / removal (admin). */
@Service
public class AlumniProfileService {

    private final AlumniRepository alumniRepository;
    private final StudentRepository studentRepository;
    private final AppUserRepository appUserRepository;
    private final AlumniEducationRepository educationRepository;
    private final AlumniOrganisationRepository alumniOrganisationRepository;
    private final CurrentAlumniResolver resolver;

    public AlumniProfileService(AlumniRepository alumniRepository,
                                StudentRepository studentRepository,
                                AppUserRepository appUserRepository,
                                AlumniEducationRepository educationRepository,
                                AlumniOrganisationRepository alumniOrganisationRepository,
                                CurrentAlumniResolver resolver) {
        this.alumniRepository = alumniRepository;
        this.studentRepository = studentRepository;
        this.appUserRepository = appUserRepository;
        this.educationRepository = educationRepository;
        this.alumniOrganisationRepository = alumniOrganisationRepository;
        this.resolver = resolver;
    }

    @Transactional(readOnly = true)
    public AlumniProfileResponse getMyProfile(String email) {
        return buildProfile(resolver.resolve(email));
    }

    @Transactional
    public AlumniProfileResponse updateContact(String email, ContactUpdateRequest request) {
        Alumni alumni = resolver.resolve(email);
        alumni.setContactNumber(request.contactNumber().trim());
        return buildProfile(alumniRepository.save(alumni));
    }

    // ---------------- admin ----------------

    @Transactional(readOnly = true)
    public List<AlumniSummaryResponse> listAll() {
        return alumniRepository.findAllWithStudent().stream()
                .map(a -> new AlumniSummaryResponse(a.getId(), a.getStudent().getRollNumber(),
                        a.getStudent().getFirstName(), a.getStudent().getLastName(),
                        a.getEmail(), a.getContactNumber()))
                .toList();
    }

    @Transactional(readOnly = true)
    public AlumniProfileResponse getProfileById(Long id) {
        Alumni alumni = alumniRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alumnus " + id + " does not exist"));
        return buildProfile(alumni);
    }

    @Transactional
    public AlumniProfileResponse create(CreateAlumniRequest request) {
        String email = request.email().trim().toLowerCase();
        String roll = request.rollNumber().trim();

        if (alumniRepository.existsByEmailIgnoreCase(email)
                || appUserRepository.existsByEmailIgnoreCase(email)
                || studentRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with the email " + email + " already exists");
        }
        if (studentRepository.existsByRollNumberIgnoreCase(roll)) {
            throw new ConflictException("Roll number " + roll + " is already registered");
        }

        Student student = studentRepository.save(new Student(roll,
                request.firstName().trim(), Mappers.clean(request.lastName()), email));

        Alumni alumni = new Alumni();
        alumni.setEmail(email);
        alumni.setContactNumber(Mappers.clean(request.contactNumber()));
        alumni.setStudent(student);
        alumni = alumniRepository.save(alumni);

        appUserRepository.save(new AppUser(email, Role.ALUMNI));
        return buildProfile(alumni);
    }

    /** Removes the alumnus, their education / work rows (DB cascade) and their login. */
    @Transactional
    public void delete(Long id) {
        Alumni alumni = alumniRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alumnus " + id + " does not exist"));
        String email = alumni.getEmail();
        alumniRepository.delete(alumni);
        alumniRepository.flush();
        appUserRepository.findByEmailIgnoreCase(email).ifPresent(appUserRepository::delete);
    }

    private AlumniProfileResponse buildProfile(Alumni a) {
        Student s = a.getStudent();
        return new AlumniProfileResponse(a.getId(), s.getRollNumber(), s.getFirstName(), s.getLastName(),
                a.getEmail(), a.getContactNumber(),
                educationRepository.findByAlumniIdOrderByPassingYearDesc(a.getId()).stream()
                        .map(Mappers::toResponse).toList(),
                alumniOrganisationRepository.findByAlumniIdWithOrganisation(a.getId()).stream()
                        .map(Mappers::toResponse).toList());
    }
}
