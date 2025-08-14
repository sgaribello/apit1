package reactiveapi.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "Name cannot be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Email should be valid")
        String email,

        @Size(max = 15, message = "Phone number cannot exceed 15 characters")
        String phone
) {
    public User toUser() {
        return new User(null, name, email, phone);
    }

    public User toUser(Long id) {
        return new User(id, name, email, phone);
    }
}