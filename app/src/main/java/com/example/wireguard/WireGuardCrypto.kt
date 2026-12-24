package com.example.wireguard

import android.util.Base64
import java.math.BigInteger
import java.security.SecureRandom

/**
 * Pure-Kotlin RFC 7748 Curve25519 (X25519) keypair & PSK generator.
 * Zero external library footprint, works on Android API 24+.
 * Output matches `wg genkey` / `wg pubkey` / `wg genpsk` 32-byte Base64 format.
 */
object WireGuardCrypto {
    private val random = SecureRandom()

    private val P: BigInteger = BigInteger.ONE.shiftLeft(255).subtract(BigInteger.valueOf(19))
    private val A24: BigInteger = BigInteger.valueOf(121665)
    private val BASE_POINT: BigInteger = BigInteger.valueOf(9)

    data class KeyPair(val privateKey: String, val publicKey: String)

    fun generateKeyPair(): KeyPair {
        val privBytes = ByteArray(32)
        random.nextBytes(privBytes)
        // RFC 7748 clamping
        privBytes[0] = (privBytes[0].toInt() and 248).toByte()
        privBytes[31] = (privBytes[31].toInt() and 127).toByte()
        privBytes[31] = (privBytes[31].toInt() or 64).toByte()

        val pubBytes = x25519(privBytes, BASE_POINT)
        return KeyPair(
            privateKey = encodeBase64(privBytes),
            publicKey = encodeBase64(pubBytes)
        )
    }

    fun generatePresharedKey(): String {
        val psk = ByteArray(32)
        random.nextBytes(psk)
        return encodeBase64(psk)
    }

    private fun encodeBase64(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun x25519(kBytes: ByteArray, uInit: BigInteger): ByteArray {
        val k = decodeLittleEndian(kBytes)
        val x1 = mod(uInit)
        var x2 = BigInteger.ONE
        var z2 = BigInteger.ZERO
        var x3 = x1
        var z3 = BigInteger.ONE
        var swap = 0

        for (t in 254 downTo 0) {
            val kt = if (k.testBit(t)) 1 else 0
            swap = swap xor kt
            if (swap != 0) {
                val tx = x2; x2 = x3; x3 = tx
                val tz = z2; z2 = z3; z3 = tz
            }
            swap = kt

            val a = mod(x2.add(z2))
            val aa = mod(a.multiply(a))
            val b = mod(x2.subtract(z2))
            val bb = mod(b.multiply(b))
            val e = mod(aa.subtract(bb))
            val c = mod(x3.add(z3))
            val d = mod(x3.subtract(z3))
            val da = mod(d.multiply(a))
            val cb = mod(c.multiply(b))
            val daPlusCb = mod(da.add(cb))
            val daMinusCb = mod(da.subtract(cb))
            x3 = mod(daPlusCb.multiply(daPlusCb))
            z3 = mod(x1.multiply(mod(daMinusCb.multiply(daMinusCb))))
            x2 = mod(aa.multiply(bb))
            z2 = mod(e.multiply(mod(aa.add(mod(A24.multiply(e))))))
        }

        if (swap != 0) {
            val tx = x2; x2 = x3; x3 = tx
            val tz = z2; z2 = z3; z3 = tz
        }

        val z2Inv = z2.modPow(P.subtract(BigInteger.TWO), P)
        val result = mod(x2.multiply(z2Inv))
        return encodeLittleEndian(result)
    }

    private fun mod(value: BigInteger): BigInteger {
        val r = value.mod(P)
        return if (r.signum() < 0) r.add(P) else r
    }

    private fun decodeLittleEndian(bytes: ByteArray): BigInteger {
        val rev = ByteArray(bytes.size)
        for (i in bytes.indices) {
            rev[bytes.size - 1 - i] = bytes[i]
        }
        return BigInteger(1, rev)
    }

    private fun encodeLittleEndian(value: BigInteger): ByteArray {
        val bigEndian = value.toByteArray()
        val out = ByteArray(32)
        var outIdx = 0
        for (i in bigEndian.size - 1 downTo 0) {
            if (outIdx >= 32) break
            out[outIdx++] = bigEndian[i]
        }
        return out
    }
}
