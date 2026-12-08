package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.AlumniOrganisationRequest;
import edu.iiitb.alumni.dto.AlumniOrganisationResponse;
import edu.iiitb.alumni.exception.BadRequestException;
import edu.iiitb.alumni.exception.ConflictException;
import edu.iiitb.alumni.exception.ResourceNotFoundException;
import edu.iiitb.alumni.model.Alumni;
import edu.iiitb.alumni.model.AlumniOrganisation;
import edu.iiitb.alumni.model.Organisation;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Add / update / delete the organisations an alumnus worked (or works) for. */
@Service
public class WorkHistoryService {

    private final AlumniOrganisationRepository repository;
    private final OrganisationRepository organisationRepository;
    private final CurrentAlumniResolver resolver;

    public WorkHistoryService(AlumniOrganisationRepository repository,
                              OrganisationRepository organisationRepository,
                              CurrentAlumniResolver resolver) {
        this.repository = repository;
        this.organisationRepository = organisationRepository;
        this.resolver = resolver;
    }

    @Transactional(readOnly = true)
    public List<AlumniOrganisationResponse> list(String email) {
        Alumni alumni = resolver.resolve(email);
        return repository.findByAlumniIdWithOrganisation(alumni.getId()).stream()
                .map(Mappers::toResponse).toList();
    }

    @Transactional
    public AlumniOrganisationResponse add(String email, AlumniOrganisationRequest request) {
        Alumni alumni = resolver.resolve(email);
        Organisation organisation = findOrganisation(request.organisationId());
        ValidationRules.checkWorkDates(request.joiningDate(), request.leavingDate());
        ensureNoDuplicate(alumni.getId(), request, null);

        AlumniOrganisation entry = new AlumniOrganisation();
        entry.setAlumni(alumni);
        apply(entry, organisation, request);
        return Mappers.toResponse(repository.save(entry));
    }

    @Transactional
    public AlumniOrganisationResponse update(String email, Long id, AlumniOrganisationRequest request) {
        Alumni alumni = resolver.resolve(email);
        AlumniOrganisation entry = find(alumni, id);
        Organisation organisation = findOrganisation(request.organisationId());
        ValidationRules.checkWorkDates(request.joiningDate(), request.leavingDate());
        ensureNoDuplicate(alumni.getId(), request, id);

        apply(entry, organisation, request);
        return Mappers.toResponse(repository.save(entry));
    }

    @Transactional
    public void delete(String email, Long id) {
        Alumni alumni = resolver.resolve(email);
        repository.delete(find(alumni, id));
    }

    private AlumniOrganisation find(Alumni alumni, Long id) {
        return repository.findByIdAndAlumniId(id, alumni.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Work record " + id + " was not found"));
    }

    private Organisation findOrganisation(Long organisationId) {
        return organisationRepository.findById(organisationId)
                .orElseThrow(() -> new BadRequestException("organisationId",
                        "The selected organisation does not exist. Refresh the list and try again"));
    }

    private void ensureNoDuplicate(Long alumniId, AlumniOrganisationRequest r, Long excludeId) {
        boolean duplicate = repository.findByAlumniIdWithOrganisation(alumniId).stream()
                .filter(ao -> !ao.getId().equals(excludeId))
                .anyMatch(ao -> ao.getOrganisation().getId().equals(r.organisationId())
                        && ao.getPosition().equalsIgnoreCase(r.position().trim())
                        && ao.getJoiningDate().equals(r.joiningDate()));
        if (duplicate) {
            throw new ConflictException("You already have this position at this organisation with the same joining date");
        }
    }

    private void apply(AlumniOrganisation entry, Organisation organisation, AlumniOrganisationRequest r) {
        entry.setOrganisation(organisation);
        entry.setPosition(r.position().trim());
        entry.setJoiningDate(r.joiningDate());
        entry.setLeavingDate(r.leavingDate());
    }
}
