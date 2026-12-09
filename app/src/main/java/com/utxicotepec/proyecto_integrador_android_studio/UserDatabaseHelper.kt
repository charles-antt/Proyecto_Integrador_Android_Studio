package com.utxicotepec.proyecto_integrador_android_studio

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class User(
    val id: Long = -1,
    val fullName: String,
    val email: String,
    val username: String,
    val role: String // "APRENDIENTE" or "INSTRUCTOR"
)

class UserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "inspirat_users.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_USERS = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_FULL_NAME = "full_name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_USERNAME = "username"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_ROLE = "role"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_USERS ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_FULL_NAME TEXT, "
                + "$COLUMN_EMAIL TEXT UNIQUE, "
                + "$COLUMN_USERNAME TEXT, "
                + "$COLUMN_PASSWORD TEXT, "
                + "$COLUMN_ROLE TEXT)")
        db.execSQL(createTableQuery)

        // Seed initial users: one aprendiente and one instructor
        seedInitialUsers(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialUsers(db: SQLiteDatabase) {
        // 1. Usuario Aprendiente por defecto
        val learnerValues = ContentValues().apply {
            put(COLUMN_FULL_NAME, "Juan Aprendiente")
            put(COLUMN_EMAIL, "aprendiente@inspirat.com")
            put(COLUMN_USERNAME, "aprendiente")
            put(COLUMN_PASSWORD, "123456")
            put(COLUMN_ROLE, "APRENDIENTE")
        }
        db.insert(TABLE_USERS, null, learnerValues)

        // 2. Usuario Instructor por defecto
        val instructorValues = ContentValues().apply {
            put(COLUMN_FULL_NAME, "María Instructora")
            put(COLUMN_EMAIL, "instructor@inspirat.com")
            put(COLUMN_USERNAME, "instructor")
            put(COLUMN_PASSWORD, "123456")
            put(COLUMN_ROLE, "INSTRUCTOR")
        }
        db.insert(TABLE_USERS, null, instructorValues)
    }

    fun addUser(fullName: String, email: String, username: String, password: String, role: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, fullName)
            put(COLUMN_EMAIL, email)
            put(COLUMN_USERNAME, username)
            put(COLUMN_PASSWORD, password)
            put(COLUMN_ROLE, role)
        }
        val result = db.insert(TABLE_USERS, null, values)
        return result != -1L
    }

    fun authenticateUser(emailOrUsername: String, password: String): User? {
        val db = readableDatabase
        val query = "SELECT * FROM $TABLE_USERS WHERE ($COLUMN_EMAIL = ? OR $COLUMN_USERNAME = ?) AND $COLUMN_PASSWORD = ?"
        val cursor = db.rawQuery(query, arrayOf(emailOrUsername, emailOrUsername, password))

        var user: User? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val fullName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))
            val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
            val role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE))
            user = User(id, fullName, email, username, role)
        }
        cursor.close()
        return user
    }

    fun emailExists(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_ID),
            "$COLUMN_EMAIL = ?",
            arrayOf(email),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}
