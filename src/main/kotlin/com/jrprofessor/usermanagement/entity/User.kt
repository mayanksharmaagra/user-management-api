package com.jrprofessor.usermanagement.entity

import com.jrprofessor.usermanagement.config.BaseEntity
import com.jrprofessor.usermanagement.enums.UserRole
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.time.OffsetDateTime

@Entity
@Table(
    name = "users",
    indexes = [
        Index(name = "idx_users_email", columnList = "email")
    ]
)
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 100)
    var name: String,

    @Column(nullable = false, unique = true, length = 255)
    var email: String,

    @Column(name = "password_hash", nullable = true , length = 100)
    var passwordHash: String?=null  ,

    @Column(nullable = false)
    var age: Int?,

    @Column(nullable = false)
    var active: Boolean = true,

    @OneToOne(
        mappedBy = "user",              // Relationship is managed by the "user" field in the Profile entity
        cascade = [CascadeType.ALL],     // Propagates all entity operations (persist, merge, remove, etc.) to Profile
        orphanRemoval = true,           // Deletes Profile if it is removed from the User relationship
        fetch = FetchType.LAZY           // Loads Profile only when it is accessed (provider-dependent for OneToOne)
    )
    var profile: Profile? = null,

    @OneToMany(
        mappedBy = "user",
        cascade = [CascadeType.ALL],     // Propagates all entity operations (persist, merge, remove, etc.) to Profile
        orphanRemoval = true,           // Deletes Profile if it is removed from the User relationship
        fetch = FetchType.LAZY          // Loads Profile only when it is accessed (provider-dependent for OneToOne)
    )
    val addresses: MutableList<Address> = mutableListOf(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var role: UserRole= UserRole.USER


): BaseEntity(){

    fun addAddress(address: Address){
        addresses.add(address)
        address.user = this
    }
    fun removeAddress(address: Address) {
        addresses.remove(address)
        address.user = null
    }
    fun assignProfile(profile: Profile) {
        this.profile = profile
        profile.user = this
    }

    fun removeProfile() {
        profile?.user = null
        profile = null
    }
}
