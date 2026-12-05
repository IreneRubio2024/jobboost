package se.jobboost.favorite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class FavoriteServiceTest {

    private FavoriteRepository favoriteRepository;
    private FavoriteService favoriteService;

    @BeforeEach
    void setUp() {
        favoriteRepository = mock(FavoriteRepository.class);
        favoriteService = new FavoriteService(favoriteRepository);
    }

    // CREATE: a new job ad is saved with status SAVED
    @Test
    void createFavoriteSuccessfully() {
        CreateFavoriteRequest request = new CreateFavoriteRequest("job123", "Software Engineer", "TechCorp", "https://example.com/job123");
        when(favoriteRepository.findByJobId("job123")).thenReturn(Optional.empty());
        when(favoriteRepository.save(any(Favorite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Favorite result = favoriteService.create(request);

        assertThat(result.getJobId()).isEqualTo("job123");
        assertThat(result.getTitle()).isEqualTo("Software Engineer");
        assertThat(result.getStatus()).isEqualTo(FavoriteStatus.SAVED);
        verify(favoriteRepository).save(any(Favorite.class));
    }

    // CREATE: the same job ad cannot be saved twice (409)
    @Test
    void createThrows409WhenJobAlreadySaved() {
        CreateFavoriteRequest request = new CreateFavoriteRequest("job123", "Software Engineer", "TechCorp", "https://example.com/job123");
        when(favoriteRepository.findByJobId("job123"))
                .thenReturn(Optional.of(new Favorite("job123", "Software Engineer", "TechCorp", "https://example.com/job123")));

        assertThatThrownBy(() -> favoriteService.create(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("409");
        verify(favoriteRepository, never()).save(any());
    }

    // UPDATE: status and notes are changed
    @Test
    void updateChangesStatusAndNotes() {
        Favorite existing = new Favorite("job123", "Software Engineer", "TechCorp", "https://example.com/job123");
        when(favoriteRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(favoriteRepository.save(any(Favorite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Favorite result = favoriteService.update(1L, new UpdateFavoriteRequest(FavoriteStatus.APPLIED, "Skickat"));

        assertThat(result.getStatus()).isEqualTo(FavoriteStatus.APPLIED);
        assertThat(result.getNotes()).isEqualTo("Skickat");
    }

    // UPDATE: a favorite that does not exist gives 404
    @Test
    void updateThrows404WhenFavoriteNotFound() {
        when(favoriteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> favoriteService.update(99L, new UpdateFavoriteRequest(FavoriteStatus.APPLIED, null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
        verify(favoriteRepository, never()).save(any());
    }

    // DELETE: an existing favorite is deleted
    @Test
    void deleteRemovesExistingFavorite() {
        when(favoriteRepository.existsById(1L)).thenReturn(true);

        favoriteService.delete(1L);

        verify(favoriteRepository).deleteById(1L);
    }

    // DELETE: a favorite that does not exist gives 404 and nothing is deleted
    @Test
    void deleteThrows404WhenFavoriteNotFound() {
        when(favoriteRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> favoriteService.delete(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
        verify(favoriteRepository, never()).deleteById(any());
    }
}
