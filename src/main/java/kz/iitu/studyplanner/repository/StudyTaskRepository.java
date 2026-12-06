package kz.iitu.studyplanner.repository;

import kz.iitu.studyplanner.model.StudyTask;
import kz.iitu.studyplanner.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {
    List<StudyTask> findByStatus(TaskStatus status);
    List<StudyTask> findBySubjectId(Long subjectId);
    List<StudyTask> findByStatusAndSubjectId(TaskStatus status, Long subjectId);
}