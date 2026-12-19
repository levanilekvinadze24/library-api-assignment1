package ge.kiu.library.repository;

import ge.kiu.library.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /** Used by Spring Security (UserDetailsService) to load the user who is logging in. */
    Optional<AppUser> findByUsernameIgnoreCase(String username);
}
