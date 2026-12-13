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

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue

class ExpirePickerTest {
    @Test fun `weights 3 to 1 pick about 75 percent access`() {
        val picker = ExpirePicker(mapOf(Expire.ACCESS_ONLY to 3, Expire.TOKENS to 1), seed = 42)
        val access = (1..10_000).count { picker.next() == Expire.ACCESS_ONLY }
        assertTrue(access in 7300..7700, "access draws: $access")
    }

    @Test fun `a zero weight is never picked`() {
        val picker = ExpirePicker(mapOf(Expire.ACCESS_ONLY to 0, Expire.TOKENS to 5), seed = 1)
        assertTrue((1..1000).all { picker.next() == Expire.TOKENS })
    }

    @Test fun `no weight at all is refused`() {
        assertThrows<IllegalArgumentException> { ExpirePicker(mapOf(Expire.TOKENS to 0), seed = null) }
    }

    @Test fun `op label names the path`() {
        assertEquals("read/refresh", readOpLabel("read", Expire.ACCESS_ONLY))
        assertEquals("read/exchange", readOpLabel("read", Expire.TOKENS))
    }
}
