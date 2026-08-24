package com.example.data.local

import androidx.room.*
import com.example.data.model.UpdateRequest
import kotlinx.coroutines.flow.Flow

@Dao
interface UpdateRequestDao {
    @Query("SELECT * FROM update_requests ORDER BY requestDate DESC")
    fun getAllUpdateRequests(): Flow<List<UpdateRequest>>

    @Query("SELECT * FROM update_requests WHERE status = 'PENDING' ORDER BY requestDate DESC")
    fun getPendingUpdateRequests(): Flow<List<UpdateRequest>>

    @Query("SELECT * FROM update_requests WHERE membershipNo = :membershipNo ORDER BY requestDate DESC")
    fun getUpdateRequestsForMember(membershipNo: String): Flow<List<UpdateRequest>>

    @Query("SELECT * FROM update_requests WHERE id = :id")
    suspend fun getUpdateRequestById(id: Long): UpdateRequest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdateRequest(request: UpdateRequest): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdateRequests(requests: List<UpdateRequest>)

    @Update
    suspend fun updateUpdateRequest(request: UpdateRequest)

    @Query("UPDATE update_requests SET status = :status, reviewedBy = :reviewedBy, adminRemarks = :adminRemarks, reviewedAt = :reviewedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, reviewedBy: String, adminRemarks: String, reviewedAt: Long)

    @Query("SELECT COUNT(*) FROM update_requests WHERE status = 'PENDING'")
    fun getPendingCount(): Flow<Int>
}
