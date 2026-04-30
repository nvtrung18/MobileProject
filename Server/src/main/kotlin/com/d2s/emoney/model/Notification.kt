package com.d2s.emoney.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "notifications")
class Notification(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(nullable = false)
    var title: String,

    @Column(nullable = false)
    var message: String,

    var type: String? = null,   // BUDGET | SAVING | REMINDER

    @Column(name = "read_status", nullable = false)
    var readStatus: Boolean = false,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
