package ge.kiu.library.service;

import ge.kiu.library.dto.UserResponse;
import ge.kiu.library.entity.AppUser;
import ge.kiu.library.exception.ResourceNotFoundException;
import ge.kiu.library.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final AppUserRepository appUserRepository;

    public UserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public UserResponse getProfile(String username) {
        return UserResponse.from(findByUsername(username));
    }

    private AppUser findByUsername(String username) {
        return appUserRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }
}
