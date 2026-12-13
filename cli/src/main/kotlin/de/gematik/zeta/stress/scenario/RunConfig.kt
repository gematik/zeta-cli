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

/** Which load scenario each attempt runs. */
enum class Scenario { LOGIN_STORM, LOGIN_AND_VSDM_STORM, REFRESH_STORM, REGISTER_STORM, DISCOVER_STORM, READ_STORM }

/**
 * The authenticated resource read performed after login in `login-and-vsdm-storm`. It's issued
 * through the client's SDK HTTP client, so the SDK drives the whole cold chain (token exchange +
 * ASL handshake) on this one request. A cached PoPP token is attached as the `PoPP` header when
 * [popp] is set. Success is any status in [expectStatus].
 */
data class VsdmRequest(
    val url: String,
    val method: String = "GET",
    val headers: Map<String, String> = emptyMap(),
    val popp: Boolean = true,
    val expectStatus: Set<Int> = setOf(200, 304),
    val opLabel: String = "vsdm",
)

/**
 * The client population: [institutions] SMC-B identities (Telematik-IDs), each running a random
 * [clientsPerInstitution] OAuth clients (workstations / PVS). `preflight` registers it; `run` drives
 * the whole of it (all clients expire and re-login). [seed] makes the fuzzy fan-out reproducible.
 */
data class CohortSpec(
    val institutions: Int,
    val clientsPerInstitution: IntRange,
    val seed: Long? = null,
)

const val DEFAULT_POPP_SERVICE_URL =
    "wss://popp.dev.poppservice.de/popp/practitioner/api/v1/token-generation-ehc"

/**
 * Batch PoPP-token settings for `zeta stress popp get`: for each roster identity, obtain
 * [perIdentity] tokens by driving the kartos Standard flow against [egkDir] card images and the
 * popp service at [serviceUrl]. [concurrency] bounds parallel identities (each spawns a kartos
 * subprocess per flow).
 */
data class PoppSpec(
    val egkDir: String?,
    val perIdentity: Int = 1,
    val serviceUrl: String = DEFAULT_POPP_SERVICE_URL,
    val kartosBin: String = "kartos",
    val scope: String = "popp",
    val concurrency: Int = 8,
)

/** A breaking-point ramp: step the admission rate up until failure/latency thresholds trip. */
data class RampSpec(
    val startPerMin: Int,
    val stepPerMin: Int,
    val stepEverySec: Long,
    val maxPerMin: Int,
    val maxFailPct: Int,
    val maxP99Ms: Long,
    val durationMs: Long?,
)
