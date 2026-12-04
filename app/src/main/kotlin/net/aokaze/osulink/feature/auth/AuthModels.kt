/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.auth

import net.aokaze.osulink.data.model.UserDto
enum class AuthStatus {
    INITIAL,
    AUTHENTICATING,
    AUTHENTICATED,
    UNAUTHENTICATED,
    ERROR,
}

data class AuthState(
    val status: AuthStatus = AuthStatus.INITIAL,
    val user: UserDto? = null,
    val errorMessage: String? = null,
    val goodbyeMessage: String? = null,
    val helloMessage: String? = null,
    val backOnlineMessage: String? = null,
)

data class AuthResult(
    val code: String? = null,
    val error: Throwable? = null,
)
