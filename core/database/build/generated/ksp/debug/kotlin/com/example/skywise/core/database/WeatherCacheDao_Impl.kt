package com.example.skywise.core.database

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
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
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class WeatherCacheDao_Impl(
  __db: RoomDatabase,
) : WeatherCacheDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWeatherCacheEntity: EntityInsertAdapter<WeatherCacheEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWeatherCacheEntity = object : EntityInsertAdapter<WeatherCacheEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `weather_cache` (`cityKey`,`cityName`,`country`,`admin1`,`latitude`,`longitude`,`timezone`,`payloadJson`,`fetchedAt`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WeatherCacheEntity) {
        statement.bindText(1, entity.cityKey)
        statement.bindText(2, entity.cityName)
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
        statement.bindText(8, entity.payloadJson)
        statement.bindLong(9, entity.fetchedAt)
      }
    }
  }

  public override suspend fun upsert(entity: WeatherCacheEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfWeatherCacheEntity.insert(_connection, entity)
  }

  public override suspend fun `get`(key: String): WeatherCacheEntity? {
    val _sql: String = "SELECT * FROM weather_cache WHERE cityKey = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
        val _columnIndexOfCityKey: Int = getColumnIndexOrThrow(_stmt, "cityKey")
        val _columnIndexOfCityName: Int = getColumnIndexOrThrow(_stmt, "cityName")
        val _columnIndexOfCountry: Int = getColumnIndexOrThrow(_stmt, "country")
        val _columnIndexOfAdmin1: Int = getColumnIndexOrThrow(_stmt, "admin1")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfTimezone: Int = getColumnIndexOrThrow(_stmt, "timezone")
        val _columnIndexOfPayloadJson: Int = getColumnIndexOrThrow(_stmt, "payloadJson")
        val _columnIndexOfFetchedAt: Int = getColumnIndexOrThrow(_stmt, "fetchedAt")
        val _result: WeatherCacheEntity?
        if (_stmt.step()) {
          val _tmpCityKey: String
          _tmpCityKey = _stmt.getText(_columnIndexOfCityKey)
          val _tmpCityName: String
          _tmpCityName = _stmt.getText(_columnIndexOfCityName)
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
          val _tmpPayloadJson: String
          _tmpPayloadJson = _stmt.getText(_columnIndexOfPayloadJson)
          val _tmpFetchedAt: Long
          _tmpFetchedAt = _stmt.getLong(_columnIndexOfFetchedAt)
          _result =
              WeatherCacheEntity(_tmpCityKey,_tmpCityName,_tmpCountry,_tmpAdmin1,_tmpLatitude,_tmpLongitude,_tmpTimezone,_tmpPayloadJson,_tmpFetchedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
