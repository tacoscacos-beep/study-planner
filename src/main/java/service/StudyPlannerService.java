package kz.iitu.studyplanner.service;

import kz.iitu.studyplanner.model.StudyTask;
import kz.iitu.studyplanner.model.Subject;
import kz.iitu.studyplanner.model.TaskStatus;
import kz.iitu.studyplanner.repository.StudyTaskRepository;
import kz.iitu.studyplanner.repository.SubjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyPlannerService {

    private final SubjectRepository subjectRepository;
    private final StudyTaskRepository taskRepository;

    public StudyPlannerService(SubjectRepository subjectRepository, StudyTaskRepository taskRepository) {
        this.subjectRepository = subjectRepository;
        this.taskRepository = taskRepository;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject createSubject(Subject subject) {
        return subjectRepository.save(subject);
    }

    public Subject updateSubject(Long id, Subject updated) {
        Subject existing = subjectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found"));
        existing.setName(updated.getName());
        existing.setSemester(updated.getSemester());
        return subjectRepository.save(existing);
    }

    public void deleteSubject(Long id) {
        if (!subjectRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found");
        }
        subjectRepository.deleteById(id);
    }

    public List<StudyTask> getAllTasks(TaskStatus status, Long subjectId) {
        if (status != null && subjectId != null) {
            return taskRepository.findByStatusAndSubjectId(status, subjectId);
        }
        if (status != null) {
            return taskRepository.findByStatus(status);
        }
        if (subjectId != null) {
            return taskRepository.findBySubjectId(subjectId);
        }
        return taskRepository.findAll();
    }

    public StudyTask createTask(Long subjectId, StudyTask task) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found"));
        task.setSubject(subject);
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        }
        return taskRepository.save(task);
    }

    public StudyTask updateTask(Long taskId, Long subjectId, StudyTask updated) {
        StudyTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        if (subjectId != null) {
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found"));
            task.setSubject(subject);
        }
        task.setTitle(updated.getTitle());
        task.setDueDate(updated.getDueDate());
        if (updated.getStatus() != null) {
            task.setStatus(updated.getStatus());
        }
        return taskRepository.save(task);
    }

    public void deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        taskRepository.deleteById(taskId);
    }

    public Map<String, Object> getSummary() {
        List<StudyTask> tasks = taskRepository.findAll();
        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
        for (TaskStatus s : TaskStatus.values()) {
            byStatus.put(s, 0L);
        }
        Map<String, Long> bySubject = new LinkedHashMap<>();
        for (Subject subj : subjectRepository.findAll()) {
            bySubject.put(subj.getName(), 0L);
        }
        for (StudyTask t : tasks) {
            byStatus.computeIfPresent(t.getStatus(), (k, v) -> v + 1);
            if (t.getSubject() != null) {
                bySubject.merge(t.getSubject().getName(), 1L, Long::sum);
            }
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalTasks", tasks.size());
        summary.put("byStatus", byStatus);
        summary.put("bySubject", bySubject);
        return summary;
    }
}