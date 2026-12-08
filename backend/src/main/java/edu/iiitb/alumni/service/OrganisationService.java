package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.OrganisationRequest;
import edu.iiitb.alumni.dto.OrganisationResponse;
import edu.iiitb.alumni.exception.ConflictException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.model.Organisation;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Master list of organisations. Read by everyone (drop-down), changed by the admin. */
@Service
public class OrganisationService {

    private final OrganisationRepository repository;
    private final AlumniOrganisationRepository alumniOrganisationRepository;

    public OrganisationService(OrganisationRepository repository,
                               AlumniOrganisationRepository alumniOrganisationRepository) {
        this.repository = repository;
        this.alumniOrganisationRepository = alumniOrganisationRepository;
    }

    @Transactional(readOnly = true)
    public List<OrganisationResponse> list() {
        return repository.findAllByOrderByNameAsc().stream().map(Mappers::toResponse).toList();
    }

    @Transactional
    public OrganisationResponse create(OrganisationRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("An organisation named \"" + name + "\" already exists");
        }
        Organisation organisation = new Organisation();
        organisation.setName(name);
        organisation.setAddress(Mappers.clean(request.address()));
        return Mappers.toResponse(repository.save(organisation));
    }

    @Transactional
    public OrganisationResponse update(Long id, OrganisationRequest request) {
        Organisation organisation = find(id);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("An organisation named \"" + name + "\" already exists");
        }
        organisation.setName(name);
        organisation.setAddress(Mappers.clean(request.address()));
        return Mappers.toResponse(repository.save(organisation));
    }

    @Transactional
    public void delete(Long id) {
        Organisation organisation = find(id);
        long inUse = alumniOrganisationRepository.countByOrganisationId(id);
        if (inUse > 0) {
            throw new ConflictException("\"" + organisation.getName() + "\" is used by " + inUse
                    + " alumni work record(s) and cannot be deleted");
        }
        repository.delete(organisation);
    }

    private Organisation find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation " + id + " does not exist"));
    }
}
