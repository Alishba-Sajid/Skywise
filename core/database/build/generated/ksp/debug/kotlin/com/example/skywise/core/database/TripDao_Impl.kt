package com.example.skywise.core.database

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TripDao_Impl(
  __db: RoomDatabase,
) : TripDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTripEntity: EntityInsertAdapter<TripEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTripEntity = object : EntityInsertAdapter<TripEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `trips` (`id`,`name`,`destinationName`,`destinationCountry`,`destinationAdmin1`,`latitude`,`longitude`,`timezone`,`startDate`,`endDate`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TripEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.destinationName)
        statement.bindText(4, entity.destinationCountry)
        val _tmpDestinationAdmin1: String? = entity.destinationAdmin1
        if (_tmpDestinationAdmin1 == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpDestinationAdmin1)
        }
        statement.bindDouble(6, entity.latitude)
        statement.bindDouble(7, entity.longitude)
        val _tmpTimezone: String? = entity.timezone
        if (_tmpTimezone == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpTimezone)
        }
        statement.bindText(9, entity.startDate)
        statement.bindText(10, entity.endDate)
        val _tmpNotes: String? = entity.notes
        if (_tmpNotes == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpNotes)
        }
      }
    }
  }

  public override suspend fun upsert(entity: TripEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfTripEntity.insert(_connection, entity)
  }

  public override fun observeTrips(): Flow<List<TripEntity>> {
    val _sql: String = "SELECT * FROM trips ORDER BY startDate DESC, id DESC"
    return createFlow(__db, false, arrayOf("trips")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDestinationName: Int = getColumnIndexOrThrow(_stmt, "destinationName")
        val _columnIndexOfDestinationCountry: Int = getColumnIndexOrThrow(_stmt,
            "destinationCountry")
        val _columnIndexOfDestinationAdmin1: Int = getColumnIndexOrThrow(_stmt, "destinationAdmin1")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfTimezone: Int = getColumnIndexOrThrow(_stmt, "timezone")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfEndDate: Int = getColumnIndexOrThrow(_stmt, "endDate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<TripEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TripEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDestinationName: String
          _tmpDestinationName = _stmt.getText(_columnIndexOfDestinationName)
          val _tmpDestinationCountry: String
          _tmpDestinationCountry = _stmt.getText(_columnIndexOfDestinationCountry)
          val _tmpDestinationAdmin1: String?
          if (_stmt.isNull(_columnIndexOfDestinationAdmin1)) {
            _tmpDestinationAdmin1 = null
          } else {
            _tmpDestinationAdmin1 = _stmt.getText(_columnIndexOfDestinationAdmin1)
          }
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpTimezone: String?
          if (_stmt.isNull(_columnIndexOfTimezone)) {
            _tmpTimezone = null
          } else {
            _tmpTimezone = _stmt.getText(_columnIndexOfTimezone)
          }
          val _tmpStartDate: String
          _tmpStartDate = _stmt.getText(_columnIndexOfStartDate)
          val _tmpEndDate: String
          _tmpEndDate = _stmt.getText(_columnIndexOfEndDate)
          val _tmpNotes: String?
          if (_stmt.isNull(_columnIndexOfNotes)) {
            _tmpNotes = null
          } else {
            _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          }
          _item =
              TripEntity(_tmpId,_tmpName,_tmpDestinationName,_tmpDestinationCountry,_tmpDestinationAdmin1,_tmpLatitude,_tmpLongitude,_tmpTimezone,_tmpStartDate,_tmpEndDate,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(id: Long) {
    val _sql: String = "DELETE FROM trips WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
