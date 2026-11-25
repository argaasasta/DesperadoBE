package com.isas.desperadobe.note.api

import com.isas.desperadobe.note.domain.NoteNotFoundException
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

  @ExceptionHandler(Exception::class)
  fun handleAll(ex: Exception): ResponseEntity<Any> {
    ex.printStackTrace()  // atau logging
    return ResponseEntity.status(500).body(ex::class.simpleName)
  }
}