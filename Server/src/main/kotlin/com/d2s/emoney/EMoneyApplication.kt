package com.d2s.emoney

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class EMoneyApplication

fun main(args: Array<String>) {
    runApplication<EMoneyApplication>(*args)
}
