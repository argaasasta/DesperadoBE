package com.isas.desperadobe.user.domain

class EmailAlreadyExistsException(email: String) :
  RuntimeException("User dengan email $email sudah terdaftar")