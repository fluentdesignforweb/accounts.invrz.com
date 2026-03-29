package app.invrz.accounts.repository;

import app.invrz.accounts.model.UserAuthSettingsModel;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAuthSettingsRepository extends JpaRepository<UserAuthSettingsModel, UUID> {

    UserAuthSettingsModel findByUserId(UUID userId);

}