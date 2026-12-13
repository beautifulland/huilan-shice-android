package com.example.shijian.data

import android.content.Context
import com.example.shijian.model.Poem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AiAnswer(
    val text: String,
    val online: Boolean,
    val note: String
)

class AiRepository(private val context: Context) {

    private val settings = AiSettings(context)

    suspend fun ask(poem: Poem, question: String): AiAnswer {
        val key = settings.key()
        if (key.isEmpty()) {
            return AiAnswer(localAnswer(poem, question), false, "还没填 Key,这是离线解析")
        }

        return withContext(Dispatchers.IO) {
            try {
                AiAnswer(remoteAnswer(poem, question, key), true, "")
            } catch (e: Exception) {
                val reason = e.message ?: "网络不太好"
                AiAnswer(localAnswer(poem, question), false, "联网失败($reason),这是离线解析")
            }
        }
    }

    // 有 key 的时候,直接把问题发给大模型

    private fun remoteAnswer(poem: Poem, question: String, key: String): String {
        val payload = JSONObject()
        payload.put("model", settings.model())
        payload.put("temperature", 0.7)

        val messages = JSONArray()
        messages.put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
        messages.put(JSONObject().put("role", "user").put("content", buildPrompt(poem, question)))
        payload.put("messages", messages)

        val connection = URL(settings.url()).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.connectTimeout = 20000
        connection.readTimeout = 40000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        connection.setRequestProperty("Authorization", "Bearer " + key)

        connection.outputStream.use { output ->
            output.write(payload.toString().toByteArray(Charsets.UTF_8))
        }

        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        if (code !in 200..299) {
            if (code == 401) {
                throw Exception("Key 不对")
            }
            throw Exception("接口返回 $code")
        }

        val json = JSONObject(body)
        val choices = json.getJSONArray("choices")
        if (choices.length() == 0) {
            throw Exception("接口没返回内容")
        }
        val answer = choices.getJSONObject(0).getJSONObject("message").getString("content")
        return cleanAnswer(answer)
    }

    private fun cleanAnswer(text: String): String {
        return text.replace("**", "")
            .replace("###", "")
            .replace("##", "")
            .trim()
    }

    private fun buildPrompt(poem: Poem, question: String): String {
        return "这是一首" + poem.dynasty + "代的诗,请只根据下面的材料回答,不确定就说不知道。\n" +
                "题目:" + poem.title + "\n" +
                "作者:" + poem.author + "\n" +
                "正文:\n" + poem.content + "\n" +
                "注释:\n" + poem.note + "\n" +
                "译文:\n" + poem.translation + "\n" +
                "赏析:\n" + poem.analysis + "\n" +
                "作者简介:" + poem.authorIntro + "\n\n" +
                "学生的问题:" + question
    }

    // 没有 key 或者没网,就用诗里现成的注释拼一个回答

    private fun localAnswer(poem: Poem, question: String): String {
        val q = question.trim()
        val head = "《" + poem.title + "》 " + poem.dynasty + " · " + poem.author + "\n\n"

        if (q.contains("背") || q.contains("记")) {
            return head + "想背下来,可以先把每一句的意思说清楚,再按顺序串:\n\n" +
                    poem.content + "\n\n" + poem.translation
        }
        if (q.contains("意思") || q.contains("翻译") || q.contains("讲") || q.contains("说什么")) {
            return head + poem.translation
        }
        if (q.contains("好") || q.contains("妙") || q.contains("赏析") || q.contains("为什么")) {
            return head + poem.analysis
        }
        if (q.contains("谁") || q.contains("作者") || q.contains("生平")) {
            return head + poem.authorIntro
        }
        if (q.contains("字") || q.contains("词") || q.contains("注")) {
            return head + poem.note
        }

        return head + poem.translation + "\n\n" + poem.analysis
    }

    companion object {
        private const val SYSTEM_PROMPT =
            "你是一位给中学生讲古诗词的老师。回答要口语化、短一点(两百字以内),不要堆术语,不要念原文。"
    }
}
