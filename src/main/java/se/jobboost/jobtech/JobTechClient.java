package se.jobboost.jobtech;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Talks to JobTech's open JobSearch API (the data behind Platsbanken).
 * The rest of the app never calls JobTech directly – only through this class.
 */
@Component
public class JobTechClient {

    private final RestClient restClient;

    public JobTechClient(RestClient.Builder builder,
                         @Value("${jobtech.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public JobTechSearchResponse search(String query, int limit, String city) {
        String fullQuery = city == null || city.isBlank() ? query : query + " " + city;
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("q", fullQuery)
                        .queryParam("limit", limit)
                        .queryParam("sort", "pubdate-desc") // newest ads first
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(JobTechSearchResponse.class);
    }

    public JobTechAdResponse getAd(String id) {
    return restClient.get()
            .uri("/ad/{id}", id)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(JobTechAdResponse.class);
}



}
