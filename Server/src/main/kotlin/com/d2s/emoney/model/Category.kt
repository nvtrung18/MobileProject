package com.d2s.emoney.model

import jakarta.persistence.*

@Entity
@Table(name = "categories")
class Category(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    // null = global/system category shared across all users
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    var user: User? = null,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var type: String,   // INCOME | EXPENSE

    var color: String? = null,
    var icon: String? = null
)
