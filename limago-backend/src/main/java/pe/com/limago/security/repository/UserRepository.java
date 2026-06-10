package pe.com.limago.security.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.security.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByDocumentTypeAndDocumentNumber(String documentType, String documentNumber);
}
