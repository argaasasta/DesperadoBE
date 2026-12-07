package com.isas.desperadobe.api

import com.isas.desperadobe.auth.application.LoginRateLimitExceededException
import com.isas.desperadobe.auth.domain.InvalidCredentialsException
import com.isas.desperadobe.note.domain.NoteNotFoundException
import com.isas.desperadobe.user.domain.EmailAlreadyExistsException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class GlobalExceptionHandler {

  @ExceptionHandler(NoteNotFoundException::class)
  fun handleNotFound(ex: NoteNotFoundException): ResponseEntity<ErrorResponse> =
    ResponseEntity.status(HttpStatus.NOT_FOUND).body(
      ErrorResponse(
        status = 404,
        error = "Not Found",
        message = ex.message ?: "Resource tidak ditemukan",
      ),
    )

  @ExceptionHandler(MethodArgumentNotValidException::class)
  fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
    val fields = ex.bindingResult.fieldErrors.map {
      ErrorResponse.FieldError(field = it.field, message = it.defaultMessage ?: "invalid")
    }
    return ResponseEntity.badRequest().body(
      ErrorResponse(
        status = 400,
        error = "Bad Request",
        message = "Request tidak valid",
        fields = fields,
      ),
    )
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException::class)
  fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException): ResponseEntity<ErrorResponse> {
    val required = ex.requiredType?.simpleName ?: "tipe"
    return ResponseEntity.badRequest().body(
      ErrorResponse(
        status = 400,
        error = "Bad Request",
        message = "Nilai '${ex.value}' tidak valid untuk field '${ex.name}' (butuh $required)",
      ),
    )
  }

  @ExceptionHandler(EmailAlreadyExistsException::class)
  fun handleEmailExists(ex: EmailAlreadyExistsException): ResponseEntity<ErrorResponse> =
    ResponseEntity.status(HttpStatus.CONFLICT).body(
      ErrorResponse(
        status = 409,
        error = "Conflict",
        message = ex.message ?: "Email sudah terdaftar",
      ),
    )

  @ExceptionHandler(InvalidCredentialsException::class)
  fun handleInvalidCredentials(ex: InvalidCredentialsException): ResponseEntity<ErrorResponse> =
    ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
      ErrorResponse(
        status = 401,
        error = "Unauthorized",
        message = ex.message ?: "Email atau password salah",
      ),
    )

  @ExceptionHandler(LoginRateLimitExceededException::class)
  fun handleLoginRateLimit(): ResponseEntity<ErrorResponse> =
    ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(
      ErrorResponse(429, "Too Many Requests", "Terlalu banyak percobaan login. Coba lagi nanti."),
    )
}
