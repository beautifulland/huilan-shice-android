package com.example.shijian.data

import android.database.Cursor
import com.example.shijian.model.Poem
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.util.Calendar

class PoemDao(private val helper: DbHelper) {

    fun getList(): List<Poem> {
        val list = ArrayList<Poem>()
        val cursor = helper.readableDatabase.rawQuery(
            "select id, title, author, dynasty, style, content from poems order by id", null
        )
        while (cursor.moveToNext()) {
            list.add(
                Poem(
                    id = cursor.getInt(0),
                    title = cursor.getString(1),
                    author = cursor.getString(2),
                    dynasty = cursor.getString(3),
                    style = cursor.getString(4),
                    content = cursor.getString(5),
                    note = "",
                    translation = "",
                    analysis = "",
                    authorIntro = ""
                )
            )
        }
        cursor.close()
        return list
    }

    fun getById(id: Int): Poem? {
        val cursor = helper.readableDatabase.rawQuery("select * from poems where id = ?", arrayOf(id.toString()))
        var poem: Poem? = null
        if (cursor.moveToFirst()) {
            poem = readPoem(cursor)
        }
        cursor.close()
        return poem
    }

    fun isFavorite(userId: Int, poemId: Int): Boolean {
        val cursor = helper.readableDatabase.rawQuery(
            "select poem_id from favorites where user_id = ? and poem_id = ?",
            arrayOf(userId.toString(), poemId.toString())
        )
        val yes = cursor.moveToFirst()
        cursor.close()
        return yes
    }

    fun addFavorite(userId: Int, poemId: Int) {
        val values = ContentValues()
        values.put("user_id", userId)
        values.put("poem_id", poemId)
        values.put("add_time", System.currentTimeMillis())
        helper.writableDatabase.insertWithOnConflict(
            "favorites", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun removeFavorite(userId: Int, poemId: Int) {
        helper.writableDatabase.delete(
            "favorites", "user_id = ? and poem_id = ?",
            arrayOf(userId.toString(), poemId.toString())
        )
    }

    fun getFavorites(userId: Int): List<Poem> {
        val list = ArrayList<Poem>()
        val cursor = helper.readableDatabase.rawQuery(
            "select p.* from favorites f join poems p on p.id = f.poem_id " +
                    "where f.user_id = ? order by f.add_time desc",
            arrayOf(userId.toString())
        )
        while (cursor.moveToNext()) {
            list.add(readPoem(cursor))
        }
        cursor.close()
        return list
    }

    fun addHistory(userId: Int, poemId: Int, durationSeconds: Int) {
        val values = ContentValues()
        values.put("user_id", userId)
        values.put("poem_id", poemId)
        values.put("read_time", System.currentTimeMillis())
        values.put("duration", durationSeconds)
        helper.writableDatabase.insert("history", null, values)
    }

    fun getHistory(userId: Int): List<Poem> {
        val list = ArrayList<Poem>()
        val cursor = helper.readableDatabase.rawQuery(
            "select p.* from poems p where p.id in " +
                    "(select poem_id from history where user_id = ? group by poem_id) " +
                    "order by (select max(read_time) from history h where h.user_id = ? and h.poem_id = p.id) desc",
            arrayOf(userId.toString(), userId.toString())
        )
        while (cursor.moveToNext()) {
            list.add(readPoem(cursor))
        }
        cursor.close()
        return list
    }

    fun favoriteCount(userId: Int): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "select count(*) from favorites where user_id = ?",
            arrayOf(userId.toString())
        )
        cursor.moveToFirst()
        val n = cursor.getInt(0)
        cursor.close()
        return n
    }

    fun historyCount(userId: Int): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "select count(distinct poem_id) from history where user_id = ?",
            arrayOf(userId.toString())
        )
        cursor.moveToFirst()
        val n = cursor.getInt(0)
        cursor.close()
        return n
    }

    fun removeHistory(userId: Int, poemId: Int) {
        helper.writableDatabase.delete(
            "history", "user_id = ? and poem_id = ?",
            arrayOf(userId.toString(), poemId.toString())
        )
    }

    fun clearHistory(userId: Int) {
        helper.writableDatabase.delete("history", "user_id = ?", arrayOf(userId.toString()))
    }

    fun todayReadCount(userId: Int): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "select count(distinct poem_id) from history where user_id = ? and read_time >= ?",
            arrayOf(userId.toString(), todayStart().toString())
        )
        cursor.moveToFirst()
        val n = cursor.getInt(0)
        cursor.close()
        return n
    }

    fun totalReadCount(userId: Int): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "select count(distinct poem_id) from history where user_id = ?",
            arrayOf(userId.toString())
        )
        cursor.moveToFirst()
        val n = cursor.getInt(0)
        cursor.close()
        return n
    }

    fun totalMinutes(userId: Int): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "select sum(duration) from history where user_id = ?",
            arrayOf(userId.toString())
        )
        cursor.moveToFirst()
        val seconds = cursor.getInt(0)
        cursor.close()
        return seconds / 60
    }

    fun last7Days(userId: Int): List<Int> {
        val result = ArrayList<Int>()
        val day = 24L * 60 * 60 * 1000
        val today = todayStart()
        for (i in 6 downTo 0) {
            val start = today - i * day
            val end = start + day
            val cursor = helper.readableDatabase.rawQuery(
                "select count(distinct poem_id) from history " +
                        "where user_id = ? and read_time >= ? and read_time < ?",
                arrayOf(userId.toString(), start.toString(), end.toString())
            )
            cursor.moveToFirst()
            result.add(cursor.getInt(0))
            cursor.close()
        }
        return result
    }

    private fun todayStart(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun readPoem(cursor: Cursor): Poem {
        return Poem(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
            author = cursor.getString(cursor.getColumnIndexOrThrow("author")),
            dynasty = cursor.getString(cursor.getColumnIndexOrThrow("dynasty")),
            style = cursor.getString(cursor.getColumnIndexOrThrow("style")),
            content = cursor.getString(cursor.getColumnIndexOrThrow("content")),
            note = cursor.getString(cursor.getColumnIndexOrThrow("note")),
            translation = cursor.getString(cursor.getColumnIndexOrThrow("translation")),
            analysis = cursor.getString(cursor.getColumnIndexOrThrow("analysis")),
            authorIntro = cursor.getString(cursor.getColumnIndexOrThrow("author_intro"))
        )
    }
}
