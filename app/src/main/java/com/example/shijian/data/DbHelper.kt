package com.example.shijian.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.shijian.model.User
import org.json.JSONArray

class DbHelper(private val context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "huilan.db"
        const val DB_VERSION = 4
    }

    // 第一次装好 App 要做的事:建表、灌诗、放一个演示账号
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "create table users (" +
                    "id integer primary key autoincrement, " +
                    "account text not null unique, " +
                    "password text not null, " +
                    "nickname text, " +
                    "signature text)"
        )
        createPoemTables(db)
        importPoems(db)

        // 演示账号,答辩的时候方便直接登进去
        val values = ContentValues()
        values.put("account", "demo")
        values.put("password", PasswordHasher.hash("123456"))
        values.put("nickname", "演示账号")
        values.put("signature", "纸上得来终觉浅")
        db.insert("users", null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 老版本升上来,把缺的表补上
        if (oldVersion < 2) {
            createPoemTables(db)
        }
        if (oldVersion == 2) {
            db.execSQL("alter table history add column duration integer default 0")
        }
        // 诗变多了,重新导一遍,已经有的跳过
        if (oldVersion < 4) {
            importPoems(db)
        }
    }

    private fun createPoemTables(db: SQLiteDatabase) {
        db.execSQL(
            "create table if not exists poems (" +
                    "id integer primary key autoincrement, " +
                    "title text, author text, dynasty text, style text, " +
                    "content text, note text, translation text, analysis text, author_intro text)"
        )
        db.execSQL(
            "create table if not exists favorites (" +
                    "user_id integer, poem_id integer, add_time integer, " +
                    "primary key (user_id, poem_id))"
        )
        db.execSQL(
            "create table if not exists history (" +
                    "id integer primary key autoincrement, " +
                    "user_id integer, poem_id integer, read_time integer, duration integer default 0)"
        )
    }

    private fun importPoems(db: SQLiteDatabase) {
        // 万一 json 坏了也别崩,大不了没有诗
        try {
            // 先把库里已有的读出来,判断重复就快了
            val existing = HashSet<String>()
            val cursor = db.rawQuery("select title, author from poems", null)
            while (cursor.moveToNext()) {
                existing.add(cursor.getString(0) + "|" + cursor.getString(1))
            }
            cursor.close()

            val json = context.assets.open("poems.json").bufferedReader().use { it.readText() }
            val array = JSONArray(json)

            db.beginTransaction()
            try {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val title = item.getString("title")
                    val author = item.getString("author")

                    if (existing.contains(title + "|" + author)) {
                        continue
                    }

                    val values = ContentValues()
                    values.put("title", title)
                    values.put("author", author)
                    values.put("dynasty", item.getString("dynasty"))
                    values.put("style", item.getString("style"))
                    values.put("content", item.getString("content"))
                    values.put("note", item.getString("note"))
                    values.put("translation", item.getString("translation"))
                    values.put("analysis", item.getString("analysis"))
                    values.put("author_intro", item.getString("authorIntro"))
                    db.insert("poems", null, values)
                    existing.add(title + "|" + author)
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } catch (e: Exception) {
            // 出错就算了,列表页会显示 0 首
        }
    }

    fun addUser(account: String, password: String, nickname: String): Long {
        val db = writableDatabase
        val values = ContentValues()
        values.put("account", account)
        values.put("password", PasswordHasher.hash(password))
        values.put("nickname", nickname)
        values.put("signature", "")
        return try {
            db.insertOrThrow("users", null, values)
        } catch (e: Exception) {
            -1
        }
    }

    fun checkLogin(account: String, password: String): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "select id, password from users where account = ?",
            arrayOf(account)
        )
        var id = -1
        if (cursor.moveToFirst()) {
            val stored = cursor.getString(1) ?: ""
            if (PasswordHasher.verify(password, stored)) {
                id = cursor.getInt(0)
                // 以前存的是明文,这次登录成功就顺手改掉
                if (PasswordHasher.isLegacy(stored)) {
                    val values = ContentValues()
                    values.put("password", PasswordHasher.hash(password))
                    db.update("users", values, "id = ?", arrayOf(id.toString()))
                }
            }
        }
        cursor.close()
        return id
    }

    fun hasAccount(account: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("select id from users where account = ?", arrayOf(account))
        val has = cursor.moveToFirst()
        cursor.close()
        return has
    }

    fun getUser(id: Int): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "select id, account, password, nickname, signature from users where id = ?",
            arrayOf(id.toString())
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(0),
                account = cursor.getString(1),
                password = cursor.getString(2),
                nickname = cursor.getString(3) ?: "",
                signature = cursor.getString(4) ?: ""
            )
        }
        cursor.close()
        return user
    }

    fun updateUser(id: Int, nickname: String, signature: String) {
        val values = ContentValues()
        values.put("nickname", nickname)
        values.put("signature", signature)
        writableDatabase.update("users", values, "id = ?", arrayOf(id.toString()))
    }
}
