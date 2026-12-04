package com.unitrack.result;

import com.unitrack.dto.GpaResponse;
import com.unitrack.dto.ResultRequest;
import com.unitrack.dto.ResultResponse;
import com.unitrack.gpa.GpaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
public class ResultApiController {

    private final ResultService resultService;
    private final GpaService gpaService;

    public ResultApiController(ResultService resultService, GpaService gpaService) {
        this.resultService = resultService;
        this.gpaService = gpaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResultResponse create(@Valid @RequestBody ResultRequest request) {
        return ResultResponse.from(resultService.create(request));
    }

    @PutMapping("/{id}")
    public ResultResponse update(@PathVariable Long id, @Valid @RequestBody ResultRequest request) {
        return ResultResponse.from(resultService.updateMarks(id, request.getMarks()));
    }

    @GetMapping("/student/{studentId}")
    public List<ResultResponse> byStudent(@PathVariable Long studentId) {
        return resultService.findByStudent(studentId).stream().map(ResultResponse::from).toList();
    }

    @GetMapping("/gpa/{studentId}")
    public GpaResponse gpa(@PathVariable Long studentId) {
        return gpaService.gpa(studentId);
    }

    @GetMapping("/cgpa/{studentId}")
    public GpaResponse cgpa(@PathVariable Long studentId) {
        return gpaService.cgpa(studentId);
    }
}
