package lk.ac.ousl.student_api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Starts the whole application against the in-memory H2 database
 * and checks that a student can be saved and read back through JPA.
 */
@SpringBootTest
@ActiveProfiles("test")
class StudentApiApplicationTests {

    @Autowired
    private StudentRepository repository;

    @Test
    void contextLoads() {
        assertThat(repository).isNotNull();
    }

    @Test
    void savesAndReadsStudent() {
        Student saved = repository.save(new Student("Nimal Perera", "nimal@example.com", "Cloud Computing"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Student::getEmail)
                .isEqualTo("nimal@example.com");
    }
}
