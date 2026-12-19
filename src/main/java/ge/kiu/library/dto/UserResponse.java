package ge.kiu.library.dto;

import ge.kiu.library.entity.AppUser;
import ge.kiu.library.entity.Role;

import java.time.LocalDateTime;

/** A user as returned by the API. The password (hash) is never included. */
public record UserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        Role role,
        boolean enabled,
        LocalDateTime createdAt
) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
