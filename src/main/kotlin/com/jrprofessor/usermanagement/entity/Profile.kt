package com.jrprofessor.usermanagement.entity

import com.jrprofessor.usermanagement.config.BaseEntity
import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "profiles")
class Profile(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var bio: String? = null,
    var city: String? = null,

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    var user: User? = null,

    @Column
    var dateOfBirth: LocalDate? = null,

    @Column(nullable = false, length = 15)
    var phone: String? = null
): BaseEntity()
