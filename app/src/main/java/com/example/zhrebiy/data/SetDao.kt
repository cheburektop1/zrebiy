package com.example.zhrebiy.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SetDao {
    @Transaction
    @Query("SELECT * FROM sets ORDER BY id")
    fun observeAll(): Flow<List<SetWithOptions>>

    @Transaction
    @Query("SELECT * FROM sets WHERE id = :id")
    suspend fun find(id: Long): SetWithOptions?

    @Insert
    suspend fun insertSet(set: SetEntity): Long

    @Update
    suspend fun updateSet(set: SetEntity)

    @Insert
    suspend fun insertOptions(options: List<OptionEntity>)

    @Query("DELETE FROM options WHERE setId = :setId")
    suspend fun deleteOptions(setId: Long)

    @Query("DELETE FROM sets WHERE id = :id")
    suspend fun deleteSet(id: Long)

    /** Сохраняет набор целиком в одной транзакции. id = 0 означает новый набор. */
    @Transaction
    suspend fun save(id: Long, name: String, options: List<String>): Long {
        val setId = if (id == 0L) {
            insertSet(SetEntity(name = name))
        } else {
            updateSet(SetEntity(id, name))
            id
        }
        deleteOptions(setId)
        insertOptions(options.mapIndexed { i, text -> OptionEntity(setId = setId, text = text, position = i) })
        return setId
    }
}
