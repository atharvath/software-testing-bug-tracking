package com.atharva.pccoeartcircle

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform