package main

import (
	"os"

	"github.com/gin-gonic/gin"
	"gorm.io/driver/postgres"
	"gorm.io/gorm"

	"userservice/controllers"
	"userservice/middleware"
	"userservice/models"
	"userservice/routes"
	"userservice/utils"
)

func main() {
	logger := utils.GetLogger()

	// Database configuration
	dsn := "host=localhost user=postgres password=postgres dbname=userservice port=5432 sslmode=disable"
	db, err := gorm.Open(postgres.Open(dsn), &gorm.Config{})
	if err != nil {
		logger.Error("Failed to connect to database: %v", err)
		os.Exit(1)
	}

	// Auto migrate the schema
	err = db.AutoMigrate(
		&models.User{},
		&models.AuthToken{},
		&models.VerificationCode{},
	)
	if err != nil {
		logger.Error("Failed to migrate database: %v", err)
		os.Exit(1)
	}

	// Initialize Redis for rate limiting
	middleware.InitRedis("localhost:6379", "", 0)

	// Initialize Gin router
	router := gin.Default()

	// Global rate limiter
	router.Use(middleware.GlobalRateLimiter())

	// Initialize controllers
	userController := controllers.NewUserController(db)

	// Setup routes
	routes.SetupRoutes(router, userController)

	// Start server
	if err := router.Run(":8080"); err != nil {
		logger.Error("Failed to start server: %v", err)
		os.Exit(1)
	}
}
