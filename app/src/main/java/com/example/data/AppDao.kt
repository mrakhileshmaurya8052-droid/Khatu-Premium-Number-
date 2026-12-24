package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Virtual Numbers
    @Query("SELECT * FROM virtual_numbers ORDER BY isAvailable DESC, createdAt DESC")
    fun observeAllNumbers(): Flow<List<VirtualNumberEntity>>

    @Query("SELECT COUNT(*) FROM virtual_numbers")
    suspend fun getNumberCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNumber(number: VirtualNumberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNumbers(numbers: List<VirtualNumberEntity>)

    @Update
    suspend fun updateNumber(number: VirtualNumberEntity)

    @Query("UPDATE virtual_numbers SET isAvailable = :available WHERE id = :id")
    suspend fun setNumberAvailability(id: Long, available: Boolean)

    @Query("DELETE FROM virtual_numbers WHERE id = :id")
    suspend fun deleteNumberById(id: Long)

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query(
        "UPDATE orders SET status = :status, adminNote = :adminNote, updatedAt = :updatedAt WHERE id = :orderId"
    )
    suspend fun updateOrderStatus(
        orderId: Long,
        status: String,
        adminNote: String,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)

    // Payment Settings
    @Query("SELECT * FROM payment_settings WHERE id = 1 LIMIT 1")
    fun observePaymentSettings(): Flow<PaymentSettingsEntity?>

    @Query("SELECT * FROM payment_settings WHERE id = 1 LIMIT 1")
    suspend fun getPaymentSettingsOnce(): PaymentSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePaymentSettings(settings: PaymentSettingsEntity)
}
