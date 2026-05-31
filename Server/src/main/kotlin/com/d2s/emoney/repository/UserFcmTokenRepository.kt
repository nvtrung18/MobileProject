package com.d2s.emoney.repository

import com.d2s.emoney.model.UserFcmToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserFcmTokenRepository : JpaRepository<UserFcmToken, Long> {
    fun findAllByUserId(userId: Long): List<UserFcmToken>
    fun findByFcmToken(fcmToken: String): UserFcmToken?
    fun deleteByFcmToken(fcmToken: String)
}
