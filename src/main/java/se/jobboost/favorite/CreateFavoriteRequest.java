package se.jobboost.favorite;

public record CreateFavoriteRequest(String jobId, String title, String company, String url) {
}