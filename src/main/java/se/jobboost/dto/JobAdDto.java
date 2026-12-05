package se.jobboost.dto;

/**
 * The simplified job ad our API returns to the frontend.
 */
public record JobAdDto(
        String id,
        String title,
        String company,
        String city,
        String published,
        String url
) {}
