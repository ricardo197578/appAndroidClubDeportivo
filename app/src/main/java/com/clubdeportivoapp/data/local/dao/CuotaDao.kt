/*
DAO de cuotas: insert, ultimaCuota(socioId), delete(id)… lo usa el
repositorio para registrar pagos y deshacer el último.
 */

// Especifica el paquete donde se encuentra esta clase
// Esto organiza el código y evita conflictos de nombres
package com.clubdeportivoapp.data.local.dao

// Importa las anotaciones y clases necesarias de Room (la librería de persistencia de Android)
import androidx.room.Dao  // Anotación para definir una interfaz DAO
import androidx.room.Insert  // Anotación para operaciones de inserción
import androidx.room.Query  // Anotación para consultas SQL personalizadas
import com.clubdeportivoapp.data.local.entities.CuotaEntity  // Importa la entidad de cuota

// Anotación @Dao: Indica que esta interfaz es un Data Access Object (DAO) de Room
// Los DAOs son responsables de definir los métodos que acceden a la base de datos
@Dao
interface CuotaDao {  // Define una interfaz (no una clase) porque Room genera la implementación automáticamente

    // Anotación @Insert: Indica que este método inserta una entidad en la base de datos
    // Room genera automáticamente el código SQL para la inserción
    // suspend: Hace que la función sea suspendible, permitiendo llamadas desde corrutinas
    // Long: Retorna el ID de la fila insertada (autogenerado por la base de datos)
    @Insert
    suspend fun insert(c: CuotaEntity): Long  // Parámetro: objeto CuotaEntity a insertar

    // Anotación @Query: Permite definir consultas SQL personalizadas
    // Consulta que selecciona la última cuota de un socio específico
    @Query("SELECT * FROM cuota WHERE socioId = :socioId ORDER BY fechaVencimiento DESC LIMIT 1")
    // SELECT * FROM cuota: Selecciona todas las columnas de la tabla 'cuota'
    // WHERE socioId = :socioId: Filtra por el ID del socio (parámetro del método)
    // ORDER BY fechaVencimiento DESC: Ordena por fecha de vencimiento en orden descendente (más reciente primero)
    // LIMIT 1: Limita el resultado a solo un registro (el más reciente)
    suspend fun ultimaCuota(socioId: Long): CuotaEntity?  // Retorna CuotaEntity o null si no existe

    // Anotación @Query: Consulta personalizada para eliminar una cuota por su ID
    @Query("DELETE FROM cuota WHERE id = :id")
    // DELETE FROM cuota: Elimina registros de la tabla 'cuota'
    // WHERE id = :id: Especifica qué registro eliminar usando el ID como parámetro
    suspend fun deleteById(id: Long)  // No retorna valor (void), solo ejecuta la eliminación
}