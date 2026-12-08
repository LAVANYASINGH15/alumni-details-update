package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.OrganisationResponse;
import edu.iiitb.alumni.service.OrganisationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only list of organisations for the drop-down (any signed-in user). */
@RestController
public class OrganisationController {

    private final OrganisationService service;

    public OrganisationController(OrganisationService service) {
        this.service = service;
    }

    @GetMapping("/api/organisations")
    public List<OrganisationResponse> list() {
        return service.list();
    }
}
