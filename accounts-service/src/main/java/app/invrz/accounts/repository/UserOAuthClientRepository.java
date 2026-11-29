package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserOAuthClientModel;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOAuthClientRepository extends JpaRepository<UserOAuthClientModel, String> {
    // user OAuth client management methods
}
