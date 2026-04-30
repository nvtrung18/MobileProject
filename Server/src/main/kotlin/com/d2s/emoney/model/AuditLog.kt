package com.d2s.emoney.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "audit_logs")
class AuditLog(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    // SET NULL on user deletion to preserve history
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    var user: User? = null,

    @Column(nullable = false)
    var action: String,             // e.g. CREATE_TRANSACTION

    @Column(name = "entity_type")
    var entityType: String? = null, // e.g. Transaction

    @Column(name = "entity_id")
    var entityId: Long? = null,

    @Column(name = "old_value")     // removed columnDefinition = "TEXT" for H2 compat
    var oldValue: String? = null,   // JSON snapshot

    @Column(name = "new_value")     // removed columnDefinition = "TEXT" for H2 compat
    var newValue: String? = null,   // JSON snapshot

    @Column(name = "created_at", nullable = false)  // renamed from "timestamp" (reserved word)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
