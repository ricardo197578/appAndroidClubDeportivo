package com.clubdeportivoapp.domain

import com.clubdeportivoapp.data.session.SessionManager
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val session: SessionManager
) { suspend operator fun invoke() = session.setUser(null) }
