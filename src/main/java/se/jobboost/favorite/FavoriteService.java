package se.jobboost.favorite;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    //read
    public List<Favorite> findAll() {
        return favoriteRepository.findAll();
    }

    //create
    public Favorite create(CreateFavoriteRequest request) {
       
       if (favoriteRepository.findByJobId(request.jobId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Favorite already exists");
        }

        Favorite favorite = new Favorite(request.jobId(), request.title(), request.company(), request.url());
      

        return favoriteRepository.save(favorite);
    }

    //update
    public Favorite update(Long id, UpdateFavoriteRequest request) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found"));

        favorite.setStatus(request.status());
        favorite.setNotes(request.notes());

        return favoriteRepository.save(favorite);
    }
     
    //delete
    public void delete(Long id) {
        if (!favoriteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found");
        }
        favoriteRepository.deleteById(id);
    }
}
