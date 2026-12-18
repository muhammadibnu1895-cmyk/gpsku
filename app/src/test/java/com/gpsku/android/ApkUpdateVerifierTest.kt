package com.gpsku.android

import org.junit.Assert.*
import org.junit.Test

class ApkUpdateVerifierTest {
    @Test fun identicalSignersAccepted() {
        assertTrue(ApkUpdateVerifier.sameSigners(setOf("a", "b"), setOf("b", "a")))
    }
    @Test fun mismatchedOrMissingSignersRejected() {
        assertFalse(ApkUpdateVerifier.sameSigners(setOf("a"), setOf("b")))
        assertFalse(ApkUpdateVerifier.sameSigners(setOf("a"), setOf("a", "b")))
        assertFalse(ApkUpdateVerifier.sameSigners(setOf("a", "b"), setOf("a")))
        assertFalse(ApkUpdateVerifier.sameSigners(emptySet(), emptySet()))
    }
}
