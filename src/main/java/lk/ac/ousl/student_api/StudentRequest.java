package lk.ac.ousl.student_api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * What a client is allowed to send when creating or updating a student.
 * The database entity (Student) is never bound directly from the request,
 * so a client cannot set fields such as "id" (prevents mass assignment).
 */
public record StudentRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String course) {
}
