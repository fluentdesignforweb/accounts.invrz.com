package models

import (
	"time"
)

// User represents the core user model that can be linked to any application
type User struct {
	ID                uint      `gorm:"primaryKey"`
	UUID             string    `gorm:"type:uuid;default:uuid_generate_v4();unique"`
	Username         string    `gorm:"unique;index"`
	Email            string    `gorm:"unique;index"`
	Phone            string    `gorm:"unique;index"`
	Password         string
	Name             string
	AvatarURL        *string
	IsEmailVerified  bool      `gorm:"default:false"`
	IsPhoneVerified  bool      `gorm:"default:false"`
	IsPasswordLess   bool      `gorm:"default:false"`
	Status           string    `gorm:"default:'active'"`  // active, suspended, deleted
	LastLogin        time.Time
	MFAEnabled       bool      `gorm:"default:false"`
	MFASecret        *string
	Preferences      JSON      `gorm:"type:jsonb;default:'{}'"`  // User preferences as JSON
	Metadata         JSON      `gorm:"type:jsonb;default:'{}'"`  // Application-specific metadata
	CreatedAt        time.Time
	UpdatedAt        time.Time
	DeletedAt        *time.Time `gorm:"index"`
}

// JSON is a wrapper for handling JSON data in GORM
type JSON map[string]interface{}

// UserProfile represents public user information
type UserProfile struct {
	UUID      string  `json:"uuid"`
	Username  string  `json:"username"`
	Name      string  `json:"name"`
	AvatarURL *string `json:"avatarUrl,omitempty"`
}

// UserSettings represents user configurable settings
type UserSettings struct {
	IsPasswordLess bool   `json:"isPasswordLess"`
	MFAEnabled    bool   `json:"mfaEnabled"`
	Email         string `json:"email"`
	Phone         string `json:"phone"`
	Name          string `json:"name"`
	AvatarURL     string `json:"avatarUrl"`
	Preferences   JSON   `json:"preferences"`
}

// AuthToken represents a JWT authentication token
type AuthToken struct {
	ID        uint      `gorm:"primaryKey"`
	UserID    uint      `gorm:"index"`
	Token     string    `gorm:"index"`
	Type      string    // access, refresh, magic-link
	ExpiresAt time.Time
	CreatedAt time.Time
	RevokedAt *time.Time
}

// VerificationCode represents email/phone verification codes or magic links
type VerificationCode struct {
	ID        uint      `gorm:"primaryKey"`
	UserID    uint      `gorm:"index"`
	Code      string    `gorm:"index"`
	Type      string    // email, phone, password-reset, magic-link
	Purpose   string    // signup, login, password-reset
	Target    string    // email or phone number
	ExpiresAt time.Time
	UsedAt    *time.Time
	CreatedAt time.Time
}
