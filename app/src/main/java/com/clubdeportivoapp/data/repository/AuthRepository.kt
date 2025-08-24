package com.clubdeportivoapp.data.repository

import com.clubdeportivoapp.data.local.dao.UsuarioDao
import com.clubdeportivoapp.data.local.entities.Rol
import com.clubdeportivoapp.data.local.entities.UsuarioEntity
import com.clubdeportivoapp.data.security.Security
import javax.inject.Inject

/*interface AuthRepository {
    suspend fun login(username: String, password: String): UsuarioEntity?
    suspend fun ensureDefaultAdmin()
}
*/


class AuthRepository @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val security: Security // clase que implementa hash/verify
) {
    suspend fun login(username: String, password: String): UsuarioEntity? {
        val user = usuarioDao.findByUsername(username) ?: return null
        return if (security.verifyPassword(password, user.salt, user.passwordHash)) user else null
    }

    //genera admin con salt + hash
    suspend fun ensureDefaultAdmin() {
        val admin = usuarioDao.findByUsername("admin")
        if (admin == null) {
            val salt = security.generateSalt()
            val hash = security.hashPassword("admin", salt)

            usuarioDao.insert(
                UsuarioEntity(
                    username = "admin",
                    role = Rol.ADMIN,
                    salt = salt,
                    passwordHash = hash
                )
            )
        }
    }




}

