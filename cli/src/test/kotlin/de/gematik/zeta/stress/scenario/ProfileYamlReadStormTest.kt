/*
 * Copyright (Change Date see Readme), gematik GmbH
 *
 * Licensed under the EUPL, Version 1.2 or - as soon they will be approved by the
 * European Commission – subsequent versions of the EUPL (the "Licence").
 * You may not use this work except in compliance with the Licence.
 *
 * You find a copy of the Licence in the "Licence" file or at
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either expressed or implied.
 * In case of changes by gematik GmbH find details in the "Readme" file.
 *
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 *
 * *******
 *
 * For additional notes and disclaimer from gematik and in case of changes by gematik find details in the "Readme" file.
 */
package de.gematik.zeta.stress.scenario

import com.github.ajalt.clikt.core.UsageError
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue

class ProfileYamlReadStormTest {
    private val request = """
        request:
          url: https://guard.example/resource
          op: read
    """.trimIndent()

    private fun load(yaml: String): RunProfile {
        val file: Path = Files.createTempFile("read-storm", ".yaml")
        try {
            Files.writeString(file, yaml)
            return ProfileYaml.load(file)
        } finally {
            Files.delete(file)
        }
    }

    @Test fun `read-storm needs a request block`() {
        val e = assertThrows<UsageError> {
            load("scenario: read-storm\nexpire-weights: {access: 3, all: 1}\n")
        }
        assertTrue("request:" in e.message.orEmpty())
    }

    @Test fun `read-storm needs expire-weights`() {
        val e = assertThrows<UsageError> { load("scenario: read-storm\n$request\n") }
        assertTrue("expire-weights" in e.message.orEmpty())
    }

    @Test fun `expire-weights all zero is refused`() {
        val e = assertThrows<UsageError> {
            load("scenario: read-storm\nexpire-weights: {access: 0, all: 0}\n$request\n")
        }
        assertTrue("expire-weights" in e.message.orEmpty())
    }

    @Test fun `read-storm loads weights and does not attach PoPP by default`() {
        val prof = load("scenario: read-storm\nexpire-weights: {access: 3, all: 1}\n$request\n")
        assertEquals(Scenario.READ_STORM, prof.scenario)
        assertEquals(mapOf(Expire.ACCESS_ONLY to 3, Expire.TOKENS to 1), prof.expireWeights)
        assertFalse(prof.request!!.popp)
    }

    @Test fun `login-and-vsdm-storm still attaches PoPP by default`() {
        val prof = load("scenario: login-and-vsdm-storm\n$request\n")
        assertTrue(prof.request!!.popp)
    }
}
