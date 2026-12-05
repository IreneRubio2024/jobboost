package se.jobboost.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import se.jobboost.dto.JobAdDto;
import se.jobboost.dto.JobDetailDto;
import se.jobboost.jobtech.JobTechAdResponse;
import se.jobboost.jobtech.JobTechClient;
import se.jobboost.jobtech.JobTechSearchResponse;
import se.jobboost.jobtech.JobTechSearchResponse.Employer;
import se.jobboost.jobtech.JobTechSearchResponse.Hit;
import se.jobboost.jobtech.JobTechSearchResponse.WorkplaceAddress;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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


    @Test
    void passesCityParameterToJobTechClient() {
        when(jobTechClient.search("java", 20, "Stockholm")).thenReturn(new JobTechSearchResponse(List.of()));

        jobService.search("java", 20, "Stockholm");

        verify(jobTechClient).search("java", 20, "Stockholm");
    }

    // ---------- Detail page: getById ----------

    // A complete ad from JobTech is converted into our JobDetailDto
    @Test
    void getByIdMapsJobTechAdToDetailDto() {
        JobTechAdResponse ad = new JobTechAdResponse(
                "123",
                "Frontendutvecklare",
                new JobTechAdResponse.Description("Vi söker en frontendutvecklare."),
                new JobTechAdResponse.Employer("Exempel AB"),
                new JobTechAdResponse.WorkplaceAddress("Storgatan 1", "11122", "Stockholm"),
                new JobTechAdResponse.Label("Vanlig anställning"),
                new JobTechAdResponse.Label("Tills vidare"),
                new JobTechAdResponse.Label("Heltid"),
                new JobTechAdResponse.Label("Fast månadslön"),
                "2026-12-02T08:00:00",
                "2027-01-01T23:59:59",
                new JobTechAdResponse.ApplicationDetails("jobb@exempel.se", null, null),
                new JobTechAdResponse.Requirements(List.of(new JobTechAdResponse.Label("Java")), List.of()),
                new JobTechAdResponse.Requirements(List.of(new JobTechAdResponse.Label("Angular")), List.of()),
                "https://arbetsformedlingen.se/platsbanken/annonser/123");
        when(jobTechClient.getAd("123")).thenReturn(ad);

        JobDetailDto dto = jobService.getById("123");

        assertThat(dto.title()).isEqualTo("Frontendutvecklare");
        assertThat(dto.company()).isEqualTo("Exempel AB");
        assertThat(dto.address()).isEqualTo("Storgatan 1, 11122, Stockholm");
        assertThat(dto.workingHours()).isEqualTo("Heltid");
        assertThat(dto.published()).isEqualTo("2026-12-02");
        assertThat(dto.deadline()).isEqualTo("2027-01-01");
        assertThat(dto.applyEmail()).isEqualTo("jobb@exempel.se");
        assertThat(dto.requirements()).containsExactly("Java");
        assertThat(dto.merits()).containsExactly("Angular");
    }

    // Real ads often lack data: the conversion must not crash
    @Test
    void getByIdHandlesMissingData() {
        JobTechAdResponse ad = new JobTechAdResponse(
                "123", "Utvecklare", null, null, null, null, null, null, null,
                null, null, null, null, null, null);
        when(jobTechClient.getAd("123")).thenReturn(ad);

        JobDetailDto dto = jobService.getById("123");

        assertThat(dto.title()).isEqualTo("Utvecklare");
        assertThat(dto.company()).isNull();
        assertThat(dto.address()).isNull();
        assertThat(dto.requirements()).isEmpty();
        assertThat(dto.merits()).isEmpty();
    }

    // JobTech answers 404 -> our API answers 404 too
    @Test
    void getByIdThrows404WhenJobTechReturnsNotFound() {
        when(jobTechClient.getAd("999")).thenThrow(
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, null, null));

        assertThatThrownBy(() -> jobService.getById("999"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    // An empty answer from JobTech is also treated as "not found"
    @Test
    void getByIdThrows404WhenAdIsNull() {
        when(jobTechClient.getAd("999")).thenReturn(null);

        assertThatThrownBy(() -> jobService.getById("999"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }
}
