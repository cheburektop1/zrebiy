package com.example.zhrebiy.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "sets")
data class SetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)

@Entity(
    tableName = "options",
    foreignKeys = [ForeignKey(
        entity = SetEntity::class,
        parentColumns = ["id"],
        childColumns = ["setId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("setId")],
)
data class OptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val setId: Long,
    val text: String,
    val position: Int,
)

data class SetWithOptions(
    @Embedded val set: SetEntity,
    @Relation(parentColumn = "id", entityColumn = "setId")
    val options: List<OptionEntity>,
) {
    /** Room не гарантирует порядок связанных строк, поэтому сортируем по position. */
    val texts: List<String> get() = options.sortedBy { it.position }.map { it.text }
}
