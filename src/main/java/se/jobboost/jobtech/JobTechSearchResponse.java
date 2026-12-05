package se.jobboost.jobtech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Maps only the parts of JobTech's (large) JSON response that we need.
 * Everything else in the response is ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JobTechSearchResponse(List<Hit> hits) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Hit(
            String id,
            String headline,
            Employer employer,
            @JsonProperty("workplace_address") WorkplaceAddress workplaceAddress,
            @JsonProperty("publication_date") String publicationDate,
            @JsonProperty("webpage_url") String webpageUrl
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Employer(String name) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorkplaceAddress(String municipality) {}
}
