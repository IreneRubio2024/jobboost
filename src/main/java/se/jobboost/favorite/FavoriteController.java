package se.jobboost.favorite;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // GET /api/favorites
    @GetMapping
    public List<Favorite> findAll() {
        return favoriteService.findAll();
    }

    // POST /api/favorites (save)
    @PostMapping 
    @ResponseStatus (HttpStatus.CREATED)
    public Favorite create(@RequestBody CreateFavoriteRequest request) {
        return favoriteService.create(request);
    }

    // PUT /api/favorites/{id}
    @PutMapping ("/{id}")
    public Favorite update(@PathVariable Long id, @RequestBody UpdateFavoriteRequest request) {
        return favoriteService.update(id, request);
    }

    // DELETE /api/favorites/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        favoriteService.delete(id);
}
}
