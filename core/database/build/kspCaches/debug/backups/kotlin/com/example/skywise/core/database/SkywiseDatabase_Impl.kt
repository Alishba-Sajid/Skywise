package com.example.skywise.core.database

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SkywiseDatabase_Impl : SkywiseDatabase() {
  private val _cityDao: Lazy<CityDao> = lazy {
    CityDao_Impl(this)
  }

  private val _weatherCacheDao: Lazy<WeatherCacheDao> = lazy {
    WeatherCacheDao_Impl(this)
  }

  private val _tripDao: Lazy<TripDao> = lazy {
    TripDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "ad71646aa0f345f4a3670a786a80bef3", "8b0824817124c975d39c930e81daad28") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `saved_cities` (`key` TEXT NOT NULL, `name` TEXT NOT NULL, `country` TEXT NOT NULL, `admin1` TEXT, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `timezone` TEXT, `isDefault` INTEGER NOT NULL, `isCurrentLocation` INTEGER NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`key`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `weather_cache` (`cityKey` TEXT NOT NULL, `cityName` TEXT NOT NULL, `country` TEXT NOT NULL, `admin1` TEXT, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `timezone` TEXT, `payloadJson` TEXT NOT NULL, `fetchedAt` INTEGER NOT NULL, PRIMARY KEY(`cityKey`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `trips` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `destinationName` TEXT NOT NULL, `destinationCountry` TEXT NOT NULL, `destinationAdmin1` TEXT, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `timezone` TEXT, `startDate` TEXT NOT NULL, `endDate` TEXT NOT NULL, `notes` TEXT)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ad71646aa0f345f4a3670a786a80bef3')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `saved_cities`")
        connection.execSQL("DROP TABLE IF EXISTS `weather_cache`")
        connection.execSQL("DROP TABLE IF EXISTS `trips`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsSavedCities: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavedCities.put("key", TableInfo.Column("key", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("country", TableInfo.Column("country", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("admin1", TableInfo.Column("admin1", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("latitude", TableInfo.Column("latitude", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("longitude", TableInfo.Column("longitude", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("timezone", TableInfo.Column("timezone", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("isDefault", TableInfo.Column("isDefault", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("isCurrentLocation", TableInfo.Column("isCurrentLocation",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedCities.put("savedAt", TableInfo.Column("savedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavedCities: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavedCities: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSavedCities: TableInfo = TableInfo("saved_cities", _columnsSavedCities,
            _foreignKeysSavedCities, _indicesSavedCities)
        val _existingSavedCities: TableInfo = read(connection, "saved_cities")
        if (!_infoSavedCities.equals(_existingSavedCities)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |saved_cities(com.example.skywise.core.database.SavedCityEntity).
              | Expected:
              |""".trimMargin() + _infoSavedCities + """
              |
              | Found:
              |""".trimMargin() + _existingSavedCities)
        }
        val _columnsWeatherCache: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWeatherCache.put("cityKey", TableInfo.Column("cityKey", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("cityName", TableInfo.Column("cityName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("country", TableInfo.Column("country", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("admin1", TableInfo.Column("admin1", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("latitude", TableInfo.Column("latitude", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("longitude", TableInfo.Column("longitude", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("timezone", TableInfo.Column("timezone", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("payloadJson", TableInfo.Column("payloadJson", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherCache.put("fetchedAt", TableInfo.Column("fetchedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWeatherCache: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWeatherCache: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWeatherCache: TableInfo = TableInfo("weather_cache", _columnsWeatherCache,
            _foreignKeysWeatherCache, _indicesWeatherCache)
        val _existingWeatherCache: TableInfo = read(connection, "weather_cache")
        if (!_infoWeatherCache.equals(_existingWeatherCache)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |weather_cache(com.example.skywise.core.database.WeatherCacheEntity).
              | Expected:
              |""".trimMargin() + _infoWeatherCache + """
              |
              | Found:
              |""".trimMargin() + _existingWeatherCache)
        }
        val _columnsTrips: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTrips.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("destinationName", TableInfo.Column("destinationName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("destinationCountry", TableInfo.Column("destinationCountry", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("destinationAdmin1", TableInfo.Column("destinationAdmin1", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("latitude", TableInfo.Column("latitude", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("longitude", TableInfo.Column("longitude", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("timezone", TableInfo.Column("timezone", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("startDate", TableInfo.Column("startDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("endDate", TableInfo.Column("endDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("notes", TableInfo.Column("notes", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTrips: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTrips: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTrips: TableInfo = TableInfo("trips", _columnsTrips, _foreignKeysTrips,
            _indicesTrips)
        val _existingTrips: TableInfo = read(connection, "trips")
        if (!_infoTrips.equals(_existingTrips)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |trips(com.example.skywise.core.database.TripEntity).
              | Expected:
              |""".trimMargin() + _infoTrips + """
              |
              | Found:
              |""".trimMargin() + _existingTrips)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "saved_cities", "weather_cache",
        "trips")
  }

  public override fun clearAllTables() {
    super.performClear(false, "saved_cities", "weather_cache", "trips")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(CityDao::class, CityDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(WeatherCacheDao::class, WeatherCacheDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(TripDao::class, TripDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun cityDao(): CityDao = _cityDao.value

  public override fun weatherCacheDao(): WeatherCacheDao = _weatherCacheDao.value

  public override fun tripDao(): TripDao = _tripDao.value
}
