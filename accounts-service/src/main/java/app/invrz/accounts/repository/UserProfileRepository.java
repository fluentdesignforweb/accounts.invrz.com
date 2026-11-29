package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserProfileModel;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfileModel, UUID> {
    // user profile management methods
}
