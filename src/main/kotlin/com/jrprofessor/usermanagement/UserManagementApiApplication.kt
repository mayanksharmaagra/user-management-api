package com.jrprofessor.usermanagement

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class UserManagementApiApplication

fun main(args: Array<String>) {
	runApplication<UserManagementApiApplication>(*args)
}
