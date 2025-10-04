package middleware

import (
	"context"
	"fmt"
	"net/http"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/redis/go-redis/v9"
)

var redisClient *redis.Client

func InitRedis(addr string, password string, db int) {
	redisClient = redis.NewClient(&redis.Options{
		Addr:     addr,
		Password: password,
		DB:       db,
	})
}

// GlobalRateLimiter limits requests by IP address
func GlobalRateLimiter() gin.HandlerFunc {
	return func(c *gin.Context) {
		ip := c.ClientIP()
		key := fmt.Sprintf("rate:global:%s", ip)
		
		count, err := redisClient.Get(context.Background(), key).Int()
		if err != nil && err != redis.Nil {
			c.AbortWithStatusJSON(http.StatusInternalServerError, gin.H{
				"error": "Rate limiting error",
			})
			return
		}

		if count >= 100 { // 100 requests per minute
			c.AbortWithStatusJSON(http.StatusTooManyRequests, gin.H{
				"error": "Rate limit exceeded",
			})
			return
		}

		pipe := redisClient.Pipeline()
		pipe.Incr(context.Background(), key)
		pipe.Expire(context.Background(), key, time.Minute)
		_, err = pipe.Exec(context.Background())
		if err != nil {
			c.AbortWithStatusJSON(http.StatusInternalServerError, gin.H{
				"error": "Rate limiting error",
			})
			return
		}

		c.Next()
	}
}

// MonthlyRateLimiter limits specific actions by user ID on a monthly basis
func MonthlyRateLimiter(action string) gin.HandlerFunc {
	return func(c *gin.Context) {
		userID, exists := c.Get("userID")
		if !exists {
			c.AbortWithStatusJSON(http.StatusUnauthorized, gin.H{
				"error": "User not authenticated",
			})
			return
		}

		key := fmt.Sprintf("rate:monthly:%s:%v:%s", action, userID, time.Now().Format("2006-01"))
		
		count, err := redisClient.Get(context.Background(), key).Int()
		if err != nil && err != redis.Nil {
			c.AbortWithStatusJSON(http.StatusInternalServerError, gin.H{
				"error": "Rate limiting error",
			})
			return
		}

		var limit int
		switch action {
		case "password_change":
			limit = 3
		case "email_change":
			limit = 2
		default:
			limit = 10
		}

		if count >= limit {
			c.AbortWithStatusJSON(http.StatusTooManyRequests, gin.H{
				"error": fmt.Sprintf("Monthly limit for %s exceeded", action),
			})
			return
		}

		pipe := redisClient.Pipeline()
		pipe.Incr(context.Background(), key)
		pipe.Expire(context.Background(), key, 31*24*time.Hour) // Keep for a month
		_, err = pipe.Exec(context.Background())
		if err != nil {
			c.AbortWithStatusJSON(http.StatusInternalServerError, gin.H{
				"error": "Rate limiting error",
			})
			return
		}

		c.Next()
	}
}
