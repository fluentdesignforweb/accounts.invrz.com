package controllers

import (
	"fmt"
	"net/http"
	"strings"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/golang-jwt/jwt/v5"
	"golang.org/x/crypto/bcrypt"
	"gorm.io/gorm"

	"userservice/models"
	"userservice/utils"
)

type UserController struct {
	db     *gorm.DB
	logger *utils.Logger
}

func NewUserController(db *gorm.DB) *UserController {
	return &UserController{
		db:     db,
		logger: utils.GetLogger(),
	}
}

// Login handles both password and magic link authentication
func (uc *UserController) Login(c *gin.Context) {
	var req struct {
		Username string `json:"username"` // Can be email or phone
		Password string `json:"password,omitempty"`
	}

	if err := c.BindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "Invalid request"})
		return
	}

	var user models.User
	result := uc.db.Where("email = ? OR phone = ?", req.Username, req.Username).First(&user)
	if result.Error != nil {
		c.JSON(http.StatusUnauthorized, gin.H{
			"success": false,
			"message": "Invalid credentials",
		})
		return
	}

	if user.IsPasswordLess || req.Password == "" {
		// Generate magic link token
		token, err := uc.generateVerificationCode(user.ID, "magic-link", "login", req.Username)
		if err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to generate magic link"})
			return
		}

		// In production, send this via email/SMS
		c.JSON(http.StatusOK, gin.H{
			"success": true,
			"twofa": true,
			"email": user.Email,
			"purpose": "login",
			"expiresIn": 900,
			"message": "Magic link sent for verification",
			"token": token, // Remove in production
		})
		return
	}

	// Password-based authentication
	if err := bcrypt.CompareHashAndPassword([]byte(user.Password), []byte(req.Password)); err != nil {
		c.JSON(http.StatusUnauthorized, gin.H{
			"success": false,
			"message": "Invalid credentials",
		})
		return
	}

	// Generate 2FA verification code
	token, err := uc.generateVerificationCode(user.ID, "2fa", "login", user.Email)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to generate 2FA code"})
		return
	}

	c.JSON(http.StatusOK, gin.H{
		"success": true,
		"twofa": true,
		"email": user.Email,
		"purpose": "login",
		"expiresIn": 900,
		"message": "2FA code sent for verification",
		"token": token, // Remove in production
	})
}

// Signup handles new user registration
func (uc *UserController) Signup(c *gin.Context) {
	var req struct {
		Email    string `json:"email" binding:"required,email"`
		Password string `json:"password,omitempty"`
		Name     string `json:"name" binding:"required"`
		Phone    string `json:"phone,omitempty"`
	}

	if err := c.BindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "Invalid request"})
		return
	}

	// Check if user already exists
	var existingUser models.User
	if err := uc.db.Where("email = ? OR phone = ?", req.Email, req.Phone).First(&existingUser).Error; err == nil {
		c.JSON(http.StatusConflict, gin.H{
			"success": false,
			"message": "User already exists",
		})
		return
	}

	hashedPassword := ""
	if req.Password != "" {
		hashed, err := bcrypt.GenerateFromPassword([]byte(req.Password), bcrypt.DefaultCost)
		if err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Password hashing failed"})
			return
		}
		hashedPassword = string(hashed)
	}

	user := models.User{
		Email:          req.Email,
		Password:       hashedPassword,
		Name:          req.Name,
		Phone:         req.Phone,
		IsPasswordLess: hashedPassword == "",
	}

	if err := uc.db.Create(&user).Error; err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to create user"})
		return
	}

	// Generate verification code
	token, err := uc.generateVerificationCode(user.ID, "email", "signup", user.Email)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to generate verification code"})
		return
	}

	c.JSON(http.StatusOK, gin.H{
		"success": true,
		"twofa": true,
		"email": user.Email,
		"purpose": "signup",
		"expiresIn": 900,
		"message": "Verification code sent",
		"token": token, // Remove in production
	})
}

// VerifyMagicLink validates magic links and 2FA codes
func (uc *UserController) VerifyMagicLink(c *gin.Context) {
	tokenString := c.GetHeader("Authorization")
	if !strings.HasPrefix(tokenString, "Bearer ") {
		c.JSON(http.StatusUnauthorized, gin.H{"error": "Invalid token format"})
		return
	}
	tokenString = strings.TrimPrefix(tokenString, "Bearer ")

	var verificationCode models.VerificationCode
	if err := uc.db.Where("code = ? AND used_at IS NULL AND expires_at > ?", tokenString, time.Now()).
		First(&verificationCode).Error; err != nil {
		c.JSON(http.StatusUnauthorized, gin.H{"message": "Invalid or expired verification code"})
		return
	}

	// Mark code as used
	verificationCode.UsedAt = &time.Now()
	uc.db.Save(&verificationCode)

	// Get user
	var user models.User
	if err := uc.db.First(&user, verificationCode.UserID).Error; err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "User not found"})
		return
	}

	// Generate JWT token
	token := jwt.NewWithClaims(jwt.SigningMethodHS256, jwt.MapClaims{
		"user_id": user.ID,
		"uuid":    user.UUID,
		"role":    "user",
		"exp":     time.Now().Add(24 * time.Hour).Unix(),
	})

	tokenString, err := token.SignedString([]byte(jwtSecret))
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to generate token"})
		return
	}

	// Update last login
	user.LastLogin = time.Now()
	uc.db.Save(&user)

	c.JSON(http.StatusOK, gin.H{
		"accessToken": tokenString,
		"username":    user.Email,
		"role":       "user",
		"verified":   true,
	})
}

// GetUserSettings returns the user's settings
func (uc *UserController) GetUserSettings(c *gin.Context) {
	userID, _ := c.Get("userID")
	
	var user models.User
	if err := uc.db.First(&user, userID).Error; err != nil {
		c.JSON(http.StatusNotFound, gin.H{"error": "User not found"})
		return
	}

	settings := models.UserSettings{
		IsPasswordLess: user.IsPasswordLess,
		MFAEnabled:    user.MFAEnabled,
		Email:         user.Email,
		Phone:         user.Phone,
		Name:          user.Name,
		AvatarURL:     "",
		Preferences:   user.Preferences,
	}
	if user.AvatarURL != nil {
		settings.AvatarURL = *user.AvatarURL
	}

	c.JSON(http.StatusOK, settings)
}

// SetAuthMethod updates the user's authentication method
func (uc *UserController) SetAuthMethod(c *gin.Context) {
	userID, _ := c.Get("userID")
	
	var req struct {
		IsPasswordLess bool `json:"isPasswordLess" binding:"required"`
	}

	if err := c.BindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "Invalid request"})
		return
	}

	result := uc.db.Model(&models.User{}).Where("id = ?", userID).
		Update("is_password_less", req.IsPasswordLess)
	
	if result.Error != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to update auth method"})
		return
	}

	c.JSON(http.StatusOK, gin.H{
		"message": "Auth method changed successfully",
	})
}

// Helper function to generate verification codes
func (uc *UserController) generateVerificationCode(userID uint, codeType, purpose, target string) (string, error) {
	// Generate random code or token
	code := fmt.Sprintf("%d", time.Now().UnixNano()) // Replace with proper random token generation

	verificationCode := models.VerificationCode{
		UserID:    userID,
		Code:      code,
		Type:      codeType,
		Purpose:   purpose,
		Target:    target,
		ExpiresAt: time.Now().Add(15 * time.Minute),
	}

	if err := uc.db.Create(&verificationCode).Error; err != nil {
		return "", err
	}

	return code, nil
}
