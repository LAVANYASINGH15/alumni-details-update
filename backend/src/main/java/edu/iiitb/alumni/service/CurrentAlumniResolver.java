package edu.iiitb.alumni.service;

import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.model.Alumni;
import edu.iiitb.alumni.repository.AlumniRepository;
import org.springframework.stereotype.Component;

/** Finds the Alumni record that belongs to the signed-in Google account. */
@Component
public class CurrentAlumniResolver {

    private final AlumniRepository alumniRepository;

    public CurrentAlumniResolver(AlumniRepository alumniRepository) {
        this.alumniRepository = alumniRepository;
    }

    public Alumni resolve(String email) {
        return alumniRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No alumni record is linked to " + email + ". Please contact the administrator."));
    }
}
