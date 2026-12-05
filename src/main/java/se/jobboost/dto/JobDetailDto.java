package se.jobboost.dto;

import java.util.List;

public record JobDetailDto(
        String id,
        String title,
        String company,
        String address,
        String employmentType,
        String duration,
        String workingHours,
        String salary,
        String published,
        String deadline,
        String description,
        String applyEmail,
        String applyUrl,
        List<String> requirements,
        List<String> merits,
        String url
) {}