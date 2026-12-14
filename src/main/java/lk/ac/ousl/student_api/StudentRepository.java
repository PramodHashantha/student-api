package lk.ac.ousl.student_api;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data generates the SQL for save, findAll, findById and delete at runtime.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
