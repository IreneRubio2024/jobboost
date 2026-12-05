package se.jobboost.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import se.jobboost.dto.JobAdDto;
import se.jobboost.dto.JobDetailDto;
import se.jobboost.jobtech.JobTechAdResponse;
import se.jobboost.jobtech.JobTechClient;
import se.jobboost.jobtech.JobTechSearchResponse;
import se.jobboost.jobtech.JobTechSearchResponse.Hit;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    // ---------- Detail page: GET /api/jobs/{id} ----------

    public JobDetailDto getById(String id) {
        JobTechAdResponse ad;
        try {
            ad = jobTechClient.getAd(id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job ad not found");
        }
        if (ad == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job ad not found");
        }
        return toDetailDto(ad);
    }

    private JobDetailDto toDetailDto(JobTechAdResponse ad) {
        return new JobDetailDto(
                ad.id(),
                ad.headline(),
                ad.employer() != null ? ad.employer().name() : null,
                address(ad.workplaceAddress()),
                label(ad.employmentType()),
                label(ad.duration()),
                label(ad.workingHoursType()),
                label(ad.salaryType()),
                date(ad.publicationDate()),
                date(ad.applicationDeadline()),
                ad.description() != null ? ad.description().text() : null,
                ad.applicationDetails() != null ? ad.applicationDetails().email() : null,
                ad.applicationDetails() != null ? ad.applicationDetails().url() : null,
                labels(ad.mustHave()),
                labels(ad.niceToHave()),
                ad.webpageUrl());
    }

    // --- Small helpers that protect against missing data (null) ---

    private String label(JobTechAdResponse.Label value) {
        return value != null ? value.label() : null;
    }

    private String date(String dateTime) {
        // "2026-12-02T08:00:00" -> "2026-12-02"
        return dateTime != null && dateTime.length() >= 10 ? dateTime.substring(0, 10) : dateTime;
    }

    private String address(JobTechAdResponse.WorkplaceAddress a) {
        if (a == null) {
            return null;
        }
        return Stream.of(a.streetAddress(), a.postcode(), a.municipality())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(", "));
    }

    private List<String> labels(JobTechAdResponse.Requirements r) {
        if (r == null) {
            return List.of();
        }
        return Stream.concat(
                        r.skills() != null ? r.skills().stream() : Stream.empty(),
                        r.workExperiences() != null ? r.workExperiences().stream() : Stream.empty())
                .map(JobTechAdResponse.Label::label)
                .toList();
    }
}
