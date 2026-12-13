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

import kotlin.random.Random

/**
 * Picks which state a `read-storm` attempt wipes, by the profile's `expire-weights`. One picker is
 * shared by all in-flight attempts, so draws are serialized.
 */
class ExpirePicker(weights: Map<Expire, Int>, seed: Long?) {
    private val choices = weights.filterValues { it > 0 }.toList()
    private val total = choices.sumOf { it.second }
    private val rng = seed?.let { Random(it) } ?: Random.Default

    init {
        require(total > 0) { "expire weights need at least one positive entry" }
    }

    @Synchronized
    fun next(): Expire {
        var n = rng.nextInt(total)
        for ((expire, weight) in choices) {
            if (n < weight) return expire
            n -= weight
        }
        error("unreachable")
    }
}

/** The path the SDK takes inside the read, so a report shows refresh and exchange latency apart. */
fun readOpLabel(base: String, expire: Expire): String = when (expire) {
    Expire.ACCESS_ONLY -> "$base/refresh"
    Expire.TOKENS -> "$base/exchange"
    else -> error("read-storm does not expire $expire")
}
