package se.jobboost.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.jobboost.dto.JobAdDto;
import se.jobboost.jobtech.JobTechClient;
import se.jobboost.jobtech.JobTechSearchResponse;
import se.jobboost.jobtech.JobTechSearchResponse.Employer;
import se.jobboost.jobtech.JobTechSearchResponse.Hit;
import se.jobboost.jobtech.JobTechSearchResponse.WorkplaceAddress;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobServiceTest {

    private JobTechClient jobTechClient;
    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobTechClient = mock(JobTechClient.class);
        jobService = new JobService(jobTechClient);
    }

    @Test
    void mapsJobTechHitToJobAdDto() {
        Hit hit = new Hit(
                "123",
                "Frontendutvecklare",
                new Employer("Exempel AB"),
                new WorkplaceAddress("Stockholm"),
                "2026-12-03T10:15:00",
                "https://arbetsformedlingen.se/platsbanken/annonser/123");
        when(jobTechClient.search("frontend", 20, null))
                .thenReturn(new JobTechSearchResponse(List.of(hit)));

        List<JobAdDto> result = jobService.search("frontend", 20, null);

        assertThat(result).containsExactly(new JobAdDto(
                "123",
                "Frontendutvecklare",
                "Exempel AB",
                "Stockholm",
                "2026-12-03",
                "https://arbetsformedlingen.se/platsbanken/annonser/123"));
    }

    @Test
    void handlesMissingEmployerAndAddress() {
        Hit hit = new Hit("1", "Utvecklare", null, null, null, null);
        when(jobTechClient.search("java", 20, null))
                .thenReturn(new JobTechSearchResponse(List.of(hit)));

        JobAdDto dto = jobService.search("java", 20, null).get(0);

        assertThat(dto.company()).isNull();
        assertThat(dto.city()).isNull();
    }

    @Test
    void returnsEmptyListWhenResponseIsNull() {
        when(jobTechClient.search("java", 20, null)).thenReturn(null);

        assertThat(jobService.search("java", 20, null)).isEmpty();
    }

    @Test
    void clampsLimitToAllowedRange() {
        when(jobTechClient.search("java", 100, null)).thenReturn(new JobTechSearchResponse(List.of()));

        jobService.search("java", 5000, null);

        verify(jobTechClient).search("java", 100, null);
    }


    @Test void passesCityParameterToJobTechClient() {
        when(jobTechClient.search("java", 20, "Stockholm")).thenReturn(new JobTechSearchResponse(List.of()));

        jobService.search("java", 20, "Stockholm");

        verify(jobTechClient).search("java", 20, "Stockholm");
    }
}
