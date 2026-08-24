package com.example.data.local

import androidx.room.*
import com.example.data.model.Member
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members WHERE isArchived = 0 ORDER BY id ASC")
    fun getAllActiveMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members ORDER BY id ASC")
    fun getAllMembersIncludingArchived(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberById(id: Long): Member?

    @Query("SELECT * FROM members WHERE membershipNo = :membershipNo LIMIT 1")
    suspend fun getMemberByMembershipNo(membershipNo: String): Member?

    @Query("SELECT * FROM members WHERE membershipNo = :membershipNo LIMIT 1")
    fun getMemberByMembershipNoFlow(membershipNo: String): Flow<Member?>

    @Query("SELECT * FROM members WHERE (membershipNo = :query OR mobile = :query) AND isArchived = 0 LIMIT 1")
    suspend fun findMemberForLogin(query: String): Member?

    @Query("SELECT * FROM members WHERE (membershipNo = :membershipNo AND mobile = :mobile) AND isArchived = 0 LIMIT 1")
    suspend fun verifyMemberLogin(membershipNo: String, mobile: String): Member?

    @Query("""
        SELECT * FROM members 
        WHERE isArchived = 0 AND (
            membershipNo LIKE '%' || :query || '%' OR 
            fullName LIKE '%' || :query || '%' OR 
            malayalamName LIKE '%' || :query || '%' OR 
            mobile LIKE '%' || :query || '%' OR 
            whatsapp LIKE '%' || :query || '%' OR 
            email LIKE '%' || :query || '%' OR 
            area LIKE '%' || :query || '%' OR 
            pincode LIKE '%' || :query || '%' OR 
            nativePlace LIKE '%' || :query || '%' OR 
            nativeDistrict LIKE '%' || :query || '%'
        )
        ORDER BY fullName ASC
    """)
    fun searchMembers(query: String): Flow<List<Member>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<Member>)

    @Update
    suspend fun updateMember(member: Member)

    @Query("UPDATE members SET isArchived = 1 WHERE id = :id")
    suspend fun archiveMember(id: Long)

    @Query("UPDATE members SET isArchived = 0 WHERE id = :id")
    suspend fun unarchiveMember(id: Long)

    @Delete
    suspend fun deleteMember(member: Member)

    @Query("DELETE FROM members WHERE id = :id")
    suspend fun deleteMemberById(id: Long)

    @Query("DELETE FROM members")
    suspend fun clearAllMembers()

    @Query("SELECT COUNT(*) FROM members WHERE isArchived = 0")
    fun getTotalActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM members WHERE membershipStatus = 'Active' AND isArchived = 0")
    fun getActiveStatusCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM members WHERE membershipStatus = 'Inactive' AND isArchived = 0")
    fun getInactiveStatusCount(): Flow<Int>
}
