package com.jrprofessor.usermanagement.entity

import com.jrprofessor.usermanagement.config.BaseEntity
import jakarta.persistence.*

@Entity
@Table(
    name = "addresses", indexes = [
        Index(
            name = "idx_addresses_user_id",
            columnList = "user_id"
        )
    ]
)
class Address(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    var addressType: String,

    var addressLine: String,

    @Column(nullable = false)
    var city: String,

    @Column(nullable = false)
    var state: String?,

    @Column(nullable = false)
    var country: String,

    @Column(nullable = false)
    var postalCode: String?,


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User? = null,
): BaseEntity()