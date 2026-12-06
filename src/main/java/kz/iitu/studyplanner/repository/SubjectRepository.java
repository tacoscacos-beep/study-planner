package kz.iitu.studyplanner.repository;

import kz.iitu.studyplanner.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
}