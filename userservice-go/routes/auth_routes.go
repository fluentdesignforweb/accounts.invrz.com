package routes

import (
	"userservice/controllers"
	"userservice/middleware"

	"github.com/gin-gonic/gin"
)

func SetupRoutes(router *gin.Engine, userController *controllers.UserController) {
	// Public routes
	router.POST("/api/login", userController.Login)
	router.POST("/api/signup", userController.Signup)
	router.POST("/api/magic-link", userController.VerifyMagicLink)

	// Protected routes
	auth := router.Group("/api")
	auth.Use(middleware.AuthMiddleware())
	{
		auth.POST("/logout", userController.Logout)
		auth.GET("/user/getusersettings", userController.GetUserSettings)
		auth.POST("/user/setauthmethod", 
			middleware.MonthlyRateLimiter("auth_method_change"),
			userController.SetAuthMethod)
	}
}
