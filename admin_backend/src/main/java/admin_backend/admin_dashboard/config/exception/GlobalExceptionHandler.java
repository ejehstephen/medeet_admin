package admin_backend.admin_dashboard.config.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorModel> handleGenericException(Exception e) {
        ErrorModel errorModel = new ErrorModel(e.getMessage() != null ? e.getMessage() : "An unexpected error occurred",
                HttpStatus.INTERNAL_SERVER_ERROR.value());
        System.err.println("Exception caught in GlobalExceptionHandler: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorModel);
    }

    // You can add more specific exception handlers here (e.g.,
    // EntityNotFoundException, IllegalArgumentException, etc.)
}
