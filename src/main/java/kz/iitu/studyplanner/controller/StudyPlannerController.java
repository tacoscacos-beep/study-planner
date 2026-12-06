package kz.iitu.studyplanner.controller;

import jakarta.validation.Valid;
import kz.iitu.studyplanner.model.StudyTask;
import kz.iitu.studyplanner.model.Subject;
import kz.iitu.studyplanner.model.TaskStatus;
import kz.iitu.studyplanner.service.StudyPlannerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StudyPlannerController {

    private final StudyPlannerService service;

    public StudyPlannerController(StudyPlannerService service) {
        this.service = service;
    }

    @GetMapping("/subjects")
    public List<Subject> getSubjects() {
        return service.getAllSubjects();
    }

    @PostMapping("/subjects")
    @ResponseStatus(HttpStatus.CREATED)
    public Subject createSubject(@Valid @RequestBody Subject subject) {
        return service.createSubject(subject);
    }

    @PutMapping("/subjects/{id}")
    public Subject updateSubject(@PathVariable Long id, @Valid @RequestBody Subject subject) {
        return service.updateSubject(id, subject);
    }

    @DeleteMapping("/subjects/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubject(@PathVariable Long id) {
        service.deleteSubject(id);
    }

    @GetMapping("/tasks")
    public List<StudyTask> getTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Long subjectId
    ) {
        return service.getAllTasks(status, subjectId);
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public StudyTask createTask(
            @RequestParam Long subjectId,
            @Valid @RequestBody StudyTask task
    ) {
        return service.createTask(subjectId, task);
    }

    @PutMapping("/tasks/{id}")
    public StudyTask updateTask(
            @PathVariable Long id,
            @RequestParam(required = false) Long subjectId,
            @Valid @RequestBody StudyTask task
    ) {
        return service.updateTask(id, subjectId, task);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        service.deleteTask(id);
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        return service.getSummary();
    }
}