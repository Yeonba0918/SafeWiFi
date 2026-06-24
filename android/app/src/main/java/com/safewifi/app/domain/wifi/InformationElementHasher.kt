package com.safewifi.app.domain.wifi

import java.security.MessageDigest

object InformationElementHasher {
    fun hash(byteArrays: List<ByteArray>?): String? {
        if (byteArrays.isNullOrEmpty()) return null
        val digest = MessageDigest.getInstance("SHA-256")
        byteArrays.forEach { bytes ->
            digest.update(bytes.size.toByte())
            digest.update(bytes)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
