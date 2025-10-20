package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserModel, UUID> {
    Optional<UserModel> findByEmail(String email);
    Optional<UserModel> findByPhone(String phone);
    Optional<UserModel> findByUserId(UUID userId);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    boolean existsByUserId(UUID userId);
}
