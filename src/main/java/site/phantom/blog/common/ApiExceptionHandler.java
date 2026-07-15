package site.phantom.blog.common;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiResponse<Map<String, String>>> validation(MethodArgumentNotValidException error) {
    var details = error.getBindingResult().getFieldErrors().stream()
      .collect(java.util.stream.Collectors.toMap(e -> e.getField(), e -> e.getDefaultMessage() == null ? "参数无效" : e.getDefaultMessage(), (a, b) -> a));
    return ResponseEntity.badRequest().body(new ApiResponse<>(400, "请求参数不正确", details));
  }
  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<ApiResponse<Void>> badRequest(IllegalArgumentException error) {
    return ResponseEntity.badRequest().body(new ApiResponse<>(400, error.getMessage(), null));
  }
  @ExceptionHandler(java.util.NoSuchElementException.class)
  ResponseEntity<ApiResponse<Void>> notFound(java.util.NoSuchElementException error) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(404, error.getMessage(), null));
  }
}
