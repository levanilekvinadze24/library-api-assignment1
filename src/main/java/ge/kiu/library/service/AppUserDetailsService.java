package ge.kiu.library.service;

import ge.kiu.library.entity.AppUser;
import ge.kiu.library.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Connects Spring Security to the database: when a request arrives with HTTP Basic credentials,
 * Spring Security calls loadUserByUsername(...) and compares the sent password with the stored
 * BCrypt hash using the PasswordEncoder bean from SecurityConfig.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    // Constructor injection
    public AppUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = appUserRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.withUsername(user.getUsername())
                .password(user.getPassword())      // BCrypt hash from the database
                .roles(user.getRole().name())      // -> authority ROLE_USER
                .disabled(!user.isEnabled())
                .build();
    }
}
