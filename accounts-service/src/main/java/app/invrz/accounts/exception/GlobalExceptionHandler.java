package app.invrz.accounts.exception;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<?> handleUserExists(UserAlreadyExistsException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneral(Exception ex) {
        // String errorStack = new String();
        // for(StackTraceElement element : ex.getStackTrace()){
        //     errorStack += element.toString() + "\n";
        // }
        return ResponseEntity.internalServerError().body(new ErrorResponse("Unexpected Error Occurred"));
        // - " + ex + "\n" + errorStack
    }

    static class ErrorResponse {
        public final String error;
        public ErrorResponse(String error) {
            this.error = error;
        }
    }
}
