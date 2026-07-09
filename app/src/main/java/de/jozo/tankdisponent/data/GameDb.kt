package de.jozo.tankdisponent.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "savegame")
data class SaveGameEntity(
    @PrimaryKey val id: Int = 1,
    val json: String
)

@Dao
interface SaveDao {
    @Query("SELECT * FROM savegame WHERE id = 1")
    suspend fun laden(): SaveGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun speichern(e: SaveGameEntity)
}

@Database(entities = [SaveGameEntity::class], version = 1, exportSchema = false)
abstract class GameDb : RoomDatabase() {
    abstract fun dao(): SaveDao
}
