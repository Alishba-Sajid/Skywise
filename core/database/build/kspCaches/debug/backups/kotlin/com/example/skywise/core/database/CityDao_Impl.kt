package com.example.skywise.core.database

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class CityDao_Impl(
  __db: RoomDatabase,
) : CityDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSavedCityEntity: EntityInsertAdapter<SavedCityEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSavedCityEntity = object : EntityInsertAdapter<SavedCityEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `saved_cities` (`key`,`name`,`country`,`admin1`,`latitude`,`longitude`,`timezone`,`isDefault`,`isCurrentLocation`,`savedAt`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavedCityEntity) {
        statement.bindText(1, entity.key)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.country)
        val _tmpAdmin1: String? = entity.admin1
        if (_tmpAdmin1 == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpAdmin1)
        }
        statement.bindDouble(5, entity.latitude)
        statement.bindDouble(6, entity.longitude)
        val _tmpTimezone: String? = entity.timezone
        if (_tmpTimezone == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpTimezone)
        }
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        val _tmp_1: Int = if (entity.isCurrentLocation) 1 else 0
        statement.bindLong(9, _tmp_1.toLong())
        statement.bindLong(10, entity.savedAt)
      }
    }
  }

  public override suspend fun upsert(city: SavedCityEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfSavedCityEntity.insert(_connection, city)
  }

  public override suspend fun setDefault(key: String): Unit = performInTransactionSuspending(__db) {
    super@CityDao_Impl.setDefault(key)
  }

  public override fun observeCities(): Flow<List<SavedCityEntity>> {
    val _sql: String = "SELECT * FROM saved_cities ORDER BY isDefault DESC, savedAt DESC"
    return createFlow(__db, false, arrayOf("saved_cities")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfKey: Int = getColumnIndexOrThrow(_stmt, "key")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCountry: Int = getColumnIndexOrThrow(_stmt, "country")
        val _columnIndexOfAdmin1: Int = getColumnIndexOrThrow(_stmt, "admin1")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfTimezone: Int = getColumnIndexOrThrow(_stmt, "timezone")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _columnIndexOfIsCurrentLocation: Int = getColumnIndexOrThrow(_stmt, "isCurrentLocation")
        val _columnIndexOfSavedAt: Int = getColumnIndexOrThrow(_stmt, "savedAt")
        val _result: MutableList<SavedCityEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavedCityEntity
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfKey)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCountry: String
          _tmpCountry = _stmt.getText(_columnIndexOfCountry)
          val _tmpAdmin1: String?
          if (_stmt.isNull(_columnIndexOfAdmin1)) {
            _tmpAdmin1 = null
          } else {
            _tmpAdmin1 = _stmt.getText(_columnIndexOfAdmin1)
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
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          val _tmpIsCurrentLocation: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCurrentLocation).toInt()
          _tmpIsCurrentLocation = _tmp_1 != 0
          val _tmpSavedAt: Long
          _tmpSavedAt = _stmt.getLong(_columnIndexOfSavedAt)
          _item =
              SavedCityEntity(_tmpKey,_tmpName,_tmpCountry,_tmpAdmin1,_tmpLatitude,_tmpLongitude,_tmpTimezone,_tmpIsDefault,_tmpIsCurrentLocation,_tmpSavedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByKey(key: String) {
    val _sql: String = "DELETE FROM saved_cities WHERE `key` = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearDefault() {
    val _sql: String = "UPDATE saved_cities SET isDefault = 0"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markDefault(key: String) {
    val _sql: String = "UPDATE saved_cities SET isDefault = 1 WHERE `key` = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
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
