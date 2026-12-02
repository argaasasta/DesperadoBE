package com.isas.desperadobe.auth.api

import com.isas.desperadobe.auth.application.GoogleLoginUseCase
import com.isas.desperadobe.auth.application.LoginUseCase
import com.isas.desperadobe.auth.domain.AuthenticatedUser
import com.isas.desperadobe.user.api.UserResponse
import com.isas.desperadobe.user.application.CreateUserUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
  private val createUserUseCase: CreateUserUseCase,
  private val loginUseCase: LoginUseCase,
  private val googleLoginUseCase: GoogleLoginUseCase,
) {
  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  fun register(@Valid @RequestBody request: RegisterRequest): UserResponse =
    UserResponse.from(
      createUserUseCase.execute(
        email = request.email,
        name = request.name,
        rawPassword = request.password,
      ),
    )

  @PostMapping("/login")
  fun login(@Valid @RequestBody request: LoginRequest): LoginResponse =
    LoginResponse(
      accessToken = loginUseCase.execute(
        email = request.email,
        rawPassword = request.password,
      ),
    )

  @GetMapping("/me")
  fun me(@AuthenticationPrincipal principal: AuthenticatedUser): MeResponse =
    MeResponse(id = principal.id, email = principal.email)

  @PostMapping("/google")
  fun google(@Valid @RequestBody request: GoogleLoginRequest): LoginResponse =
    LoginResponse(
      accessToken = googleLoginUseCase.execute(request.idToken),
    )
}