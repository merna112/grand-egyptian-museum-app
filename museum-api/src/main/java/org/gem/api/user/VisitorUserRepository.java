package org.gem.api.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VisitorUserRepository extends JpaRepository<VisitorUser, Long> {
    Optional<VisitorUser> findByUsername(String username);
    boolean existsByUsername(String username);
}
