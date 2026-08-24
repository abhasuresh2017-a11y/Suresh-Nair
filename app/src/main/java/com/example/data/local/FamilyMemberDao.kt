package com.example.data.local

import androidx.room.*
import com.example.data.model.FamilyMember
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyMemberDao {
    @Query("SELECT * FROM family_members WHERE membershipNo = :membershipNo ORDER BY id ASC")
    fun getFamilyMembersFor(membershipNo: String): Flow<List<FamilyMember>>

    @Query("SELECT * FROM family_members WHERE membershipNo = :membershipNo ORDER BY id ASC")
    suspend fun getFamilyMembersListFor(membershipNo: String): List<FamilyMember>

    @Query("SELECT * FROM family_members")
    fun getAllFamilyMembers(): Flow<List<FamilyMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMember(familyMember: FamilyMember): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMembers(familyMembers: List<FamilyMember>)

    @Update
    suspend fun updateFamilyMember(familyMember: FamilyMember)

    @Delete
    suspend fun deleteFamilyMember(familyMember: FamilyMember)

    @Query("DELETE FROM family_members WHERE membershipNo = :membershipNo")
    suspend fun deleteFamilyForMember(membershipNo: String)
}
