package com.healthradar.app.data.local.dao

import androidx.room.*
import com.healthradar.app.data.local.entity.ProviderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProviderDao {
    @Query("SELECT * FROM providers WHERE id = :providerId")
    fun getProviderById(providerId: String): Flow<ProviderEntity?>

    @Query("SELECT * FROM providers WHERE status = 'approved'")
    fun getAllApprovedProviders(): Flow<List<ProviderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvider(provider: ProviderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProviders(providers: List<ProviderEntity>)

    @Update
    suspend fun updateProvider(provider: ProviderEntity)

    @Query("DELETE FROM providers WHERE id = :providerId")
    suspend fun deleteProvider(providerId: String)

    @Query("DELETE FROM providers")
    suspend fun deleteAllProviders()
}
