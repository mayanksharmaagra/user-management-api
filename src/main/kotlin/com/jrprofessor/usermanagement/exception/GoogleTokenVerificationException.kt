package com.jrprofessor.usermanagement.exception

class GoogleTokenVerificationException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)