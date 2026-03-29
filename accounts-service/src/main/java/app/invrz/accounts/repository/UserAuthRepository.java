package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserAuthModel;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAuthRepository extends JpaRepository<UserAuthModel, UUID> {
    Optional<UserAuthModel> findByEmailOrPhone(String email, String phone);

    Optional<UserAuthModel> findByEmail(String email);

    Optional<UserAuthModel> findByUsernameOrEmailOrPhone(String username, String email, String phone);
}