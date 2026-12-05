package se.jobboost.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.jobboost.dto.JobAdDto;
import se.jobboost.dto.JobDetailDto;
import se.jobboost.service.JobService;

import java.util.List;

/**
 * GET /api/jobs?q=frontend&limit=20&city=Stockholm  – search
 * GET /api/jobs/{id}                              – one job ad with all details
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

    @GetMapping("/{id}")
    public JobDetailDto getById(@PathVariable("id") String id) {
        return jobService.getById(id);
    }
}
