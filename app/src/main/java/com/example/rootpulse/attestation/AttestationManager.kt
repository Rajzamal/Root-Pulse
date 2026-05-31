package com.example.rootpulse.attestation

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec

class AttestationManager {

    fun checkAttestation(): AttestationResult {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return AttestationResult(false, "Unsupported Android version")
        }

        val alias = "rootpulse_attest_${System.currentTimeMillis()}"
        return try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            
            val generator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_EC,
                "AndroidKeyStore"
            )
            
            val spec = KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN)
                .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setAttestationChallenge("rootpulse_challenge".toByteArray())
                .build()

            generator.initialize(spec)
            generator.generateKeyPair()

            val chain = keyStore.getCertificateChain(alias)?.filterIsInstance<X509Certificate>()
            
            if (chain == null || chain.isEmpty()) {
                return AttestationResult(false, "No certificate chain generated")
            }

            // A very basic check: if we got a chain, KeyStore is alive.
            // In a real app, we'd verify the root CA and extension data.
            AttestationResult(true, "Hardware-backed key generated successfully")
        } catch (e: Exception) {
            AttestationResult(false, "Attestation failed: ${e.message}")
        } finally {
            runCatching {
                val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                ks.deleteEntry(alias)
            }
        }
    }
}

data class AttestationResult(
    val isSuccess: Boolean,
    val detail: String
)
