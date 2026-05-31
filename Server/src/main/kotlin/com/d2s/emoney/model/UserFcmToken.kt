package com.d2s.emoney.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "user_fcm_tokens")
class UserFcmToken(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(name = "fcm_token", nullable = false, unique = true)
    var fcmToken: String,

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
