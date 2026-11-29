package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserSessionModel;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionRepository extends JpaRepository<UserSessionModel, UUID> {
    Optional<UserSessionModel> findByRefreshToken(String refreshToken);
}
