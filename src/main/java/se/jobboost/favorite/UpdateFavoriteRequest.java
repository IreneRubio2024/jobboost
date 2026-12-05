package se.jobboost.favorite;


public record UpdateFavoriteRequest(FavoriteStatus status, String notes) {
}
