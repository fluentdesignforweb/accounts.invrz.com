package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserClientConnectionModel;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserClientConnectionRepository extends JpaRepository<UserClientConnectionModel, UUID> {
    // user client connection management methods
}