package se.jobboost.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.jobboost.dto.JobAdDto;
import se.jobboost.service.JobService;

import java.util.List;

/**
 * GET /api/jobs?q=frontend&limit=20&city=Stockholm
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public List<JobAdDto> search(@RequestParam(defaultValue = "frontend") String q,
                                 @RequestParam(defaultValue = "20") int limit,
                                 @RequestParam(name = "city", required = false) String city) {
        return jobService.search(q, limit, city);
    }
}

