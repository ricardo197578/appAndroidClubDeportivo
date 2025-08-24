package com.clubdeportivoapp.domain

import com.clubdeportivoapp.data.local.entities.UsuarioEntity
import com.clubdeportivoapp.data.repository.AuthRepository
import com.clubdeportivoapp.data.session.SessionManager
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repo: AuthRepository,
    private val session: SessionManager
) {
    suspend operator fun invoke(username: String, password: String): UsuarioEntity? {
        val user = repo.login(username, password)
        if (user != null) {
            session.setUser(user)   // 🔹 Guardamos sesión en DataStore
        }
        return user
    }
}
