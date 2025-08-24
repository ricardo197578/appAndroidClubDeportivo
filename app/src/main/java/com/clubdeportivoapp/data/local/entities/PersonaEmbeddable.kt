/*PersonaEmbeddable.kt
Estructura embebible (nombre, apellido, dni, etc.).
 Se guarda dentro de SocioEntity usando @Embedded.
*/
package com.clubdeportivoapp.data.local.entities
import androidx.room.ColumnInfo

data class PersonaEmbeddable(
    @ColumnInfo val nombre: String,
    @ColumnInfo val apellido: String,
    @ColumnInfo val dni: String,
    @ColumnInfo val fechaNacimientoEpoch: Long,
    @ColumnInfo val direccion: String,
    @ColumnInfo val telefono: String,
    @ColumnInfo val email: String
)


