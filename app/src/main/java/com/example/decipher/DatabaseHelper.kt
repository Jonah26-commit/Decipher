package com.example.decipher

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    "SafeNetDB",
    null,
    1
) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE scans (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                network TEXT,
                security TEXT,
                risk TEXT,
                date TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS scans")
        onCreate(db)
    }

    fun insertScan(network: String, security: String, risk: String, date: String) {

        val db = writableDatabase
        val values = ContentValues()

        values.put("network", network)
        values.put("security", security)
        values.put("risk", risk)
        values.put("date", date)

        db.insert("scans", null, values)
        db.close()
    }

    fun getAllScans(): ArrayList<String> {

        val list = ArrayList<String>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM scans ORDER BY id DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val network = cursor.getString(1)
                val security = cursor.getString(2)
                val risk = cursor.getString(3)
                val date = cursor.getString(4)

                list.add("WiFi: $network\nSecurity: $security\nRisk: $risk\nTime: $date")

            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return list
    }
}