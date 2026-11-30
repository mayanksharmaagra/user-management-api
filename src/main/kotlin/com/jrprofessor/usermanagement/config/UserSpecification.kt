package com.jrprofessor.usermanagement.config

import com.jrprofessor.usermanagement.entity.User
import org.springframework.data.jpa.domain.Specification

object UserSpecification {

    fun ageEqual(age: Int): Specification<User> =
        Specification { root, _, criteriaBuilder ->
            criteriaBuilder.equal(root.get<Int>("age"), age)
        }

    fun isActive(active: Boolean): Specification<User> =
        Specification{root, query, builder ->
            builder.equal(root.get<Boolean>("active"),active)
        }

    fun nameContainer(name: String): Specification<User> =
        Specification{
            root, query, builder ->
            builder.like(
                builder.lower(root.get("name")),
                "%${name.lowercase()}%"
            )
        }

    fun findEmail(email: String): Specification<User> =
        Specification{root, query, builder ->
            builder.equal(root.get<String>("email"),email)
        }
}