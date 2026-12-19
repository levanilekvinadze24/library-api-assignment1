package ge.kiu.library.controller;

import ge.kiu.library.dto.UserResponse;
import ge.kiu.library.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/** Protected example endpoint: only authenticated users can read their own profile. */
@RestController
@RequestMapping(value = "/api/profile", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Profile", description = "Logged-in user's profile (authentication required)")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Get the profile of the logged-in user")
    public UserResponse getProfile(Principal principal) {
        return userService.getProfile(principal.getName());
    }
}
