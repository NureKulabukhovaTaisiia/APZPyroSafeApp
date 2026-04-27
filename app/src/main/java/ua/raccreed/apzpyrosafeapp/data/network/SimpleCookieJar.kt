package ua.raccreed.apzpyrosafeapp.data.network

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/**
 * Зберігає куки між запитами (cookie auth + session для Razor / api/events).
 * Об'єднує нові Set-Cookie з уже збереженими, щоб не втрачати .AspNetCore.Cookies при оновленні session.
 */
class SimpleCookieJar : CookieJar {

    private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        val list = cookieStore.getOrPut(url.host) { mutableListOf() }
        for (c in cookies) {
            val i = list.indexOfFirst { it.name == c.name && it.domain == c.domain && it.path == c.path }
            if (i >= 0) list[i] = c else list.add(c)
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host]?.filter { it.matches(url) }.orEmpty()
    }
}
