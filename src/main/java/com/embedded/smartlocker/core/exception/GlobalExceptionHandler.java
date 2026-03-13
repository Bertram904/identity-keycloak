package com.embedded.smartlocker.core.exception;

import com.embedded.smartlocker.core.common.ApiResponse;
import com.embedded.smartlocker.core.common.ErrorCode;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * handles our custom business logic exception throwing CustomException
   *
   * @param exception
   * @return
   */
  @ExceptionHandler(CustomException.class)
  public ResponseEntity<ApiResponse<Object>> handleCustomException(CustomException exception) {
    ErrorCode errorCode = exception.getErrorCode();
    log.warn("Business Logic Exception: [{}] {}", errorCode.getCode(), errorCode.getMessage());

    ApiResponse<Object> response =
        ApiResponse.<Object>builder()
            .code(errorCode.getCode())
            .message(errorCode.getMessage())
            .build();
    return ResponseEntity.status(errorCode.getHttpStatusCode()).body(response);
  }

  /**
   * handles validation error (@Valid) and returns the standard VALIDATION_ERROR
   *
   * @param exception
   * @return
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Object>> handleValidationException(
      MethodArgumentNotValidException exception) {
    Map<String, String> errors = new HashMap<>();

    for (FieldError error : exception.getBindingResult().getFieldErrors()) {
      errors.put(error.getField(), error.getDefaultMessage());
    }

    log.warn("Validation failed: {}", errors);

    ErrorCode errorCode = ErrorCode.VALIDATION_ERROR;

    ApiResponse<Object> response =
        ApiResponse.builder()
            .code(errorCode.getCode())
            .message(errorCode.getMessage())
            .data(errors)
            .build();
    return ResponseEntity.status(errorCode.getHttpStatusCode()).body(response);
  }

  public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception exception) {
    log.error("Unexpected Internal Server error: ", exception);

    ErrorCode errorCode = ErrorCode.UNCATEGORIZED_EXCEPTION;

    ApiResponse<Object> response =
        ApiResponse.<Object>builder()
            .code(errorCode.getCode())
            .message(errorCode.getMessage())
            .build();
    return ResponseEntity.status(errorCode.getHttpStatusCode()).body(response);
  }
}
