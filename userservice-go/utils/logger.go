package utils

import (
	"log"
	"os"
	"time"
)

type Logger struct {
	InfoLogger    *log.Logger
	ErrorLogger   *log.Logger
	WarningLogger *log.Logger
}

var instance *Logger

func GetLogger() *Logger {
	if instance == nil {
		instance = &Logger{
			InfoLogger:    log.New(os.Stdout, "INFO: ", log.Ldate|log.Ltime|log.Lshortfile),
			ErrorLogger:   log.New(os.Stderr, "ERROR: ", log.Ldate|log.Ltime|log.Lshortfile),
			WarningLogger: log.New(os.Stdout, "WARNING: ", log.Ldate|log.Ltime|log.Lshortfile),
		}
	}
	return instance
}

func (l *Logger) Info(format string, v ...interface{}) {
	l.InfoLogger.Printf(format, v...)
}

func (l *Logger) Error(format string, v ...interface{}) {
	l.ErrorLogger.Printf(format, v...)
}

func (l *Logger) Warning(format string, v ...interface{}) {
	l.WarningLogger.Printf(format, v...)
}

func (l *Logger) LogRequest(method, path, ip string, duration time.Duration, statusCode int) {
	l.InfoLogger.Printf(
		"Request: %s %s | IP: %s | Duration: %v | Status: %d",
		method,
		path,
		ip,
		duration,
		statusCode,
	)
}
