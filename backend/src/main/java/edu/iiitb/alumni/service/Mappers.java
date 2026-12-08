package edu.iiitb.alumni.service;

import edu.iiitb.alumni.dto.AlumniOrganisationResponse;
import edu.iiitb.alumni.dto.EducationResponse;
import edu.iiitb.alumni.dto.OrganisationResponse;
import edu.iiitb.alumni.model.AlumniEducation;
import edu.iiitb.alumni.model.AlumniOrganisation;
import edu.iiitb.alumni.model.Organisation;

/** Entity -> DTO conversion. Call inside a transaction (lazy associations are touched). */
final class Mappers {

    private Mappers() {
    }

    static EducationResponse toResponse(AlumniEducation e) {
        return new EducationResponse(e.getId(), e.getDegree(), e.getCollegeName(),
                e.getJoiningYear(), e.getPassingYear(), e.getAddress());
    }

    static AlumniOrganisationResponse toResponse(AlumniOrganisation ao) {
        return new AlumniOrganisationResponse(ao.getId(), ao.getOrganisation().getId(),
                ao.getOrganisation().getName(), ao.getPosition(), ao.getJoiningDate(), ao.getLeavingDate());
    }

    static OrganisationResponse toResponse(Organisation o) {
        return new OrganisationResponse(o.getId(), o.getName(), o.getAddress());
    }

    /** Trims; blank becomes null so optional columns stay clean. */
    static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
