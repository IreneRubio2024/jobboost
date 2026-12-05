package se.jobboost.service;

import org.springframework.stereotype.Service;
import se.jobboost.dto.JobAdDto;
import se.jobboost.jobtech.JobTechClient;
import se.jobboost.jobtech.JobTechSearchResponse;
import se.jobboost.jobtech.JobTechSearchResponse.Hit;

import java.util.List;

/**
 * Business logic for job search: calls JobTech and converts
 * the response into our own simplified JobAdDto.
 */
@Service
public class JobService {

    static final int MIN_LIMIT = 1;
    static final int MAX_LIMIT = 100;

    private final JobTechClient jobTechClient;

    public JobService(JobTechClient jobTechClient) {
        this.jobTechClient = jobTechClient;
    }

    public List<JobAdDto> search(String query, int limit, String city) {
        int safeLimit = Math.max(MIN_LIMIT, Math.min(limit, MAX_LIMIT));

        JobTechSearchResponse response = jobTechClient.search(query, safeLimit, city);
        if (response == null || response.hits() == null) {
            return List.of();
        }

        return response.hits().stream()
                .map(this::toDto)
                .toList();
    }

    private JobAdDto toDto(Hit hit) {
        String company = hit.employer() != null ? hit.employer().name() : null;
        String city = hit.workplaceAddress() != null ? hit.workplaceAddress().municipality() : null;

        // "2026-12-03T10:15:00" -> "2026-12-03"
        String published = hit.publicationDate();
        if (published != null && published.length() >= 10) {
            published = published.substring(0, 10);
        }

        return new JobAdDto(hit.id(), hit.headline(), company, city, published, hit.webpageUrl());
    }
}
