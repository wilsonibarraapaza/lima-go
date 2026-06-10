package pe.com.limago.security.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.security.entity.AuthSession;

import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {
    Optional<AuthSession> findByJwtId(String jwtId);
}
