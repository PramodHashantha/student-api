package lk.ac.ousl.student_api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

/**
 * Plain unit tests: the repository is replaced by a Mockito mock,
 * so no database or Spring context is needed.
 */
class StudentControllerTest {

    private StudentRepository repository;
    private StudentController controller;

    @BeforeEach
    void setUp() {
        repository = mock(StudentRepository.class);
        controller = new StudentController(repository);
    }

    @Test
    void createReturns201WithSavedStudent() {
        StudentRequest input = new StudentRequest("Kamal Silva", "kamal@example.com", "Software Engineering");
        Student saved = new Student("Kamal Silva", "kamal@example.com", "Software Engineering");
        saved.setId(1L);
        when(repository.save(any(Student.class))).thenReturn(saved);

        ResponseEntity<Student> response = controller.create(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
    }

    @Test
    void getAllReturnsEveryStudent() {
        when(repository.findAll()).thenReturn(List.of(
                new Student("A", "a@example.com", "X"),
                new Student("B", "b@example.com", "Y")));

        assertThat(controller.getAll()).hasSize(2);
    }

    @Test
    void getByIdReturnsStudentWhenFound() {
        Student student = new Student("Saman", "saman@example.com", "Networking");
        student.setId(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(student));

        assertThat(controller.getById(5L).getName()).isEqualTo("Saman");
    }

    @Test
    void getByIdThrows404WhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.getById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    @Test
    void updateChangesFields() {
        Student existing = new Student("Old", "old@example.com", "Old course");
        existing.setId(3L);
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Student result = controller.update(3L, new StudentRequest("New", "new@example.com", "New course"));

        assertThat(result.getName()).isEqualTo("New");
        assertThat(result.getEmail()).isEqualTo("new@example.com");
        assertThat(result.getCourse()).isEqualTo("New course");
    }

    @Test
    void deleteReturns204() {
        Student existing = new Student("Del", "del@example.com", "C");
        existing.setId(7L);
        when(repository.findById(7L)).thenReturn(Optional.of(existing));

        ResponseEntity<Void> response = controller.delete(7L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(repository).delete(existing);
    }
}
