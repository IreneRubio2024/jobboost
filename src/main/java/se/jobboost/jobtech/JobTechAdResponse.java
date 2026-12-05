package se.jobboost.jobtech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;


  //Maps the parts of JobTech's single-ad response (GET /ad/{id}) that we show later.
 
@JsonIgnoreProperties(ignoreUnknown = true)
public record JobTechAdResponse(
        String id,
        String headline,
        Description description,
        Employer employer,
        @JsonProperty("workplace_address") WorkplaceAddress workplaceAddress,
        @JsonProperty("employment_type") Label employmentType,
        Label duration,
        @JsonProperty("working_hours_type") Label workingHoursType,
        @JsonProperty("salary_type") Label salaryType,
        @JsonProperty("publication_date") String publicationDate,
        @JsonProperty("application_deadline") String applicationDeadline,
        @JsonProperty("application_details") ApplicationDetails applicationDetails,
        @JsonProperty("must_have") Requirements mustHave,
        @JsonProperty("nice_to_have") Requirements niceToHave,
        @JsonProperty("webpage_url") String webpageUrl
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Description(String text) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Employer(String name) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorkplaceAddress(
            @JsonProperty("street_address") String streetAddress,
            String postcode,
            String municipality) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Label(String label) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ApplicationDetails(String email, String url, String reference) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Requirements(
            List<Label> skills,
            @JsonProperty("work_experiences") List<Label> workExperiences) {}
}