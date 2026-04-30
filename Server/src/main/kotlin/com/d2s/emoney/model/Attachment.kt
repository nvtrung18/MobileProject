package com.d2s.emoney.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "attachments")
class Attachment(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    var transaction: Transaction? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(name = "file_path", nullable = false)
    var filePath: String,

    @Column(name = "file_type")
    var fileType: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
