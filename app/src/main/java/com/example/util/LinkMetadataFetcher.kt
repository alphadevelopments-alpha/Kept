package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.data.model.BookmarkPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.InetAddress
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

private const val TAG = "LinkMetadataFetcher"

data class LinkMetadata(
    val imageRef: String = "",
    val title: String = ""
)

object LinkMetadataFetcher {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private const val UA_SOCIAL_PREVIEW =
        "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)"
    private const val UA_BROWSER =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    private const val MAX_HTML_BYTES = 512 * 1024 // 512 KB
    private const val MAX_IMAGE_BYTES = 8 * 1024 * 1024 // 8 MB
    private const val MIN_COVER_DIM = 80
    private const val MAX_SAVED_DIM = 1280

    private val YOUTUBE_ID_PATTERNS = listOf(
        Pattern.compile("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})"),
        Pattern.compile("youtu\\.be/([a-zA-Z0-9_-]{11})"),
        Pattern.compile("youtube\\.com/embed/([a-zA-Z0-9_-]{11})"),
        Pattern.compile("youtube\\.com/live/([a-zA-Z0-9_-]{11})"),
        Pattern.compile("[?&]v=([a-zA-Z0-9_-]{11})")
    )

    private val X_STATUS_PATTERN =
        Pattern.compile("(?:x\\.com|twitter\\.com)/([^/?#]+)/status/(\\d+)")

    private val META_TAG_PATTERN =
        Pattern.compile("<meta\\s+[^>]*>", Pattern.CASE_INSENSITIVE or Pattern.DOTALL)

    private val ATTR_PATTERN =
        Pattern.compile("([a-zA-Z_:][a-zA-Z0-9_.:-]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'=<>`]+))")

    private val LINK_IMAGE_SRC_PATTERN =
        Pattern.compile(
            "<link\\s+[^>]*rel\\s*=\\s*[\"']?image_src[\"']?[^>]*href\\s*=\\s*[\"']([^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE or Pattern.DOTALL
        )

    private val TITLE_TAG_PATTERN =
        Pattern.compile("<title[^>]*>(.*?)</title>", Pattern.CASE_INSENSITIVE or Pattern.DOTALL)

    suspend fun fetchAndPersist(
        context: Context,
        rawUrl: String,
        platformHint: BookmarkPlatform? = null
    ): LinkMetadata = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeHttpUrl(rawUrl) ?: return@withContext LinkMetadata()
        if (!isSafePublicUrl(normalizedUrl)) return@withContext LinkMetadata()

        val platform = platformHint ?: BookmarkPlatform.fromUrl(normalizedUrl)

        var imageUrl = ""
        var title = ""

        try {
            when (platform) {
                BookmarkPlatform.YOUTUBE -> {
                    val yt = fetchYouTubeMetadata(normalizedUrl)
                    imageUrl = yt.imageRef
                    title = yt.title
                }
                BookmarkPlatform.TIKTOK -> {
                    val tt = fetchTikTokOEmbed(normalizedUrl)
                    imageUrl = tt.imageRef
                    title = tt.title
                }
                BookmarkPlatform.X -> {
                    val xMeta = fetchXMetadata(normalizedUrl)
                    imageUrl = xMeta.imageRef
                    title = xMeta.title
                }
                BookmarkPlatform.INSTAGRAM, BookmarkPlatform.FACEBOOK -> {
                    val og = fetchOpenGraphMetadata(normalizedUrl, UA_SOCIAL_PREVIEW)
                    imageUrl = og.imageRef
                    title = og.title
                    if (imageUrl.isBlank()) {
                        val ogFallback = fetchOpenGraphMetadata(normalizedUrl, UA_BROWSER)
                        if (imageUrl.isBlank()) imageUrl = ogFallback.imageRef
                        if (title.isBlank()) title = ogFallback.title
                    }
                }
                BookmarkPlatform.WEB -> {
                    val og = fetchOpenGraphMetadata(normalizedUrl, UA_BROWSER)
                    imageUrl = og.imageRef
                    title = og.title
                    if (imageUrl.isBlank()) {
                        val ogSocial = fetchOpenGraphMetadata(normalizedUrl, UA_SOCIAL_PREVIEW)
                        if (imageUrl.isBlank()) imageUrl = ogSocial.imageRef
                        if (title.isBlank()) title = ogSocial.title
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Metadata fetch failed for $normalizedUrl: ${e.message}")
        }

        // Clean generic placeholder thumbnails (e.g., blank IG/FB login icon assets)
        if (isGenericPlaceholderImage(imageUrl)) {
            imageUrl = ""
        }

        val finalImageRef = if (imageUrl.isNotBlank()) {
            downloadAndSaveImage(context, imageUrl) ?: imageUrl
        } else {
            ""
        }

        LinkMetadata(
            imageRef = finalImageRef,
            title = cleanFetchedTitle(title)
        )
    }

    private fun fetchYouTubeMetadata(url: String): LinkMetadata {
        val videoId = extractYouTubeId(url)
        var title = ""
        var imageUrl = ""

        runCatching {
            val encoded = URLEncoder.encode(url, "UTF-8")
            val oembedUrl = "https://www.youtube.com/oembed?url=$encoded&format=json"
            fetchText(oembedUrl, UA_BROWSER, maxBytes = 64 * 1024)?.let { (_, body) ->
                val json = JSONObject(body)
                title = json.optString("title", "")
                imageUrl = json.optString("thumbnail_url", "")
            }
        }

        if (videoId != null) {
            val candidates = listOf(
                "https://i.ytimg.com/vi/$videoId/maxresdefault.jpg",
                "https://i.ytimg.com/vi/$videoId/sddefault.jpg",
                "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
            )
            val bestThumb = candidates.firstOrNull { isReachableImageUrl(it) }
            if (bestThumb != null) {
                imageUrl = bestThumb
            } else if (imageUrl.isBlank()) {
                imageUrl = candidates.last()
            }
        }

        if (imageUrl.isBlank() || title.isBlank()) {
            val og = fetchOpenGraphMetadata(url, UA_SOCIAL_PREVIEW)
            if (imageUrl.isBlank()) imageUrl = og.imageRef
            if (title.isBlank()) title = og.title
        }

        return LinkMetadata(imageRef = imageUrl, title = title)
    }

    private fun fetchTikTokOEmbed(url: String): LinkMetadata {
        var imageUrl = ""
        var title = ""
        runCatching {
            val encoded = URLEncoder.encode(url, "UTF-8")
            val oembedUrl = "https://www.tiktok.com/oembed?url=$encoded"
            fetchText(oembedUrl, UA_BROWSER, maxBytes = 64 * 1024)?.let { (_, body) ->
                val json = JSONObject(body)
                title = json.optString("title", "")
                imageUrl = json.optString("thumbnail_url", "")
            }
        }
        if (imageUrl.isBlank()) {
            val og = fetchOpenGraphMetadata(url, UA_SOCIAL_PREVIEW)
            if (imageUrl.isBlank()) imageUrl = og.imageRef
            if (title.isBlank()) title = og.title
        }
        return LinkMetadata(imageRef = imageUrl, title = title)
    }

    private fun fetchXMetadata(url: String): LinkMetadata {
        var imageUrl = ""
        var title = ""

        val matcher = X_STATUS_PATTERN.matcher(url)
        if (matcher.find()) {
            val user = matcher.group(1)
            val statusId = matcher.group(2)
            runCatching {
                val apiUrl = "https://api.fxtwitter.com/$user/status/$statusId"
                fetchText(apiUrl, UA_BROWSER, maxBytes = 128 * 1024)?.let { (_, body) ->
                    val root = JSONObject(body)
                    val tweet = root.optJSONObject("tweet")
                    if (tweet != null) {
                        val text = tweet.optString("text", "").trim()
                        val authorName = tweet.optJSONObject("author")?.optString("name", "").orEmpty()
                        title = when {
                            text.isNotBlank() -> text.replace("\n", " ").take(90)
                            authorName.isNotBlank() -> "Post by $authorName"
                            else -> ""
                        }
                        val mediaAll = tweet.optJSONObject("media")?.optJSONArray("all")
                        if (mediaAll != null && mediaAll.length() > 0) {
                            val first = mediaAll.optJSONObject(0)
                            imageUrl = first?.optString("thumbnail_url")?.takeIf { it.isNotBlank() }
                                ?: first?.optString("url")?.takeIf { it.isNotBlank() }
                                ?: ""
                        }
                        if (imageUrl.isBlank()) {
                            val photos = tweet.optJSONObject("media")?.optJSONArray("photos")
                            if (photos != null && photos.length() > 0) {
                                imageUrl = photos.optJSONObject(0)?.optString("url").orEmpty()
                            }
                        }
                        if (imageUrl.isBlank()) {
                            val videos = tweet.optJSONObject("media")?.optJSONArray("videos")
                            if (videos != null && videos.length() > 0) {
                                imageUrl = videos.optJSONObject(0)?.optString("thumbnail_url").orEmpty()
                            }
                        }
                    }
                }
            }
        }

        if (imageUrl.isBlank()) {
            val og = fetchOpenGraphMetadata(url, UA_SOCIAL_PREVIEW)
            if (imageUrl.isBlank()) imageUrl = og.imageRef
            if (title.isBlank()) title = og.title
        }

        return LinkMetadata(imageRef = imageUrl, title = title)
    }

    private fun fetchOpenGraphMetadata(url: String, userAgent: String): LinkMetadata {
        val fetched = fetchText(url, userAgent, maxBytes = MAX_HTML_BYTES) ?: return LinkMetadata()
        val (finalUrl, html) = fetched

        var ogImageSecure = ""
        var ogImage = ""
        var twitterImage = ""
        var ogTitle = ""
        var twitterTitle = ""

        val metaMatcher = META_TAG_PATTERN.matcher(html)
        while (metaMatcher.find()) {
            val tag = metaMatcher.group()
            val attrs = mutableMapOf<String, String>()
            val attrMatcher = ATTR_PATTERN.matcher(tag)
            while (attrMatcher.find()) {
                val key = attrMatcher.group(1)?.lowercase() ?: continue
                val value = attrMatcher.group(2)
                    ?: attrMatcher.group(3)
                    ?: attrMatcher.group(4)
                    ?: ""
                attrs[key] = value
            }

            val prop = attrs["property"]?.lowercase().orEmpty()
            val name = attrs["name"]?.lowercase().orEmpty()
            val content = unescapeHtml(attrs["content"].orEmpty()).trim()
            if (content.isBlank()) continue

            when {
                prop == "og:image:secure_url" && ogImageSecure.isBlank() -> ogImageSecure = content
                prop == "og:image" && ogImage.isBlank() -> ogImage = content
                prop == "og:image:url" && ogImage.isBlank() -> ogImage = content
                (name == "twitter:image:src" || name == "twitter:image" || prop == "twitter:image") && twitterImage.isBlank() -> {
                    twitterImage = content
                }
                prop == "og:title" && ogTitle.isBlank() -> ogTitle = content
                (name == "twitter:title" || prop == "twitter:title") && twitterTitle.isBlank() -> {
                    twitterTitle = content
                }
            }
        }

        var chosenImage = ogImageSecure.ifBlank { ogImage }.ifBlank { twitterImage }
        if (chosenImage.isBlank()) {
            val linkMatcher = LINK_IMAGE_SRC_PATTERN.matcher(html)
            if (linkMatcher.find()) {
                chosenImage = unescapeHtml(linkMatcher.group(1).orEmpty()).trim()
            }
        }

        val resolvedImage = resolveImageUrl(finalUrl, chosenImage)

        var chosenTitle = ogTitle.ifBlank { twitterTitle }
        if (chosenTitle.isBlank()) {
            val titleMatcher = TITLE_TAG_PATTERN.matcher(html)
            if (titleMatcher.find()) {
                chosenTitle = unescapeHtml(titleMatcher.group(1).orEmpty()).trim()
            }
        }

        return LinkMetadata(
            imageRef = resolvedImage,
            title = chosenTitle
        )
    }

    private fun fetchText(
        url: String,
        userAgent: String,
        maxBytes: Int
    ): Pair<String, String>? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body ?: return@use null
                val finalUrl = response.request.url.toString()
                val bytes = body.byteStream().use { input ->
                    val out = java.io.ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var total = 0
                    while (total < maxBytes) {
                        val read = input.read(buf, 0, minOf(buf.size, maxBytes - total))
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        total += read
                    }
                    out.toByteArray()
                }
                finalUrl to String(bytes, Charsets.UTF_8)
            }
        }.getOrNull()
    }

    private fun isReachableImageUrl(url: String): Boolean {
        val req = Request.Builder()
            .url(url)
            .head()
            .header("User-Agent", UA_BROWSER)
            .build()
        return runCatching {
            client.newCall(req).execute().use { resp ->
                resp.isSuccessful && (resp.header("Content-Length")?.toLongOrNull() ?: 10000L) > 2048L
            }
        }.getOrDefault(false)
    }

    private fun downloadAndSaveImage(context: Context, imageUrl: String): String? {
        if (!isSafePublicUrl(imageUrl)) return null
        val req = Request.Builder()
            .url(imageUrl)
            .header("User-Agent", UA_BROWSER)
            .header("Accept", "image/webp,image/jpeg,image/png,image/*;q=0.8")
            .build()

        return runCatching {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body ?: return@use null
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if (contentType.isNotBlank() && !contentType.startsWith("image/")) {
                    return@use null
                }

                val rawBytes = body.byteStream().use { input ->
                    val out = java.io.ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var total = 0
                    while (total < MAX_IMAGE_BYTES) {
                        val read = input.read(buf, 0, minOf(buf.size, MAX_IMAGE_BYTES - total))
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        total += read
                    }
                    out.toByteArray()
                }
                if (rawBytes.isEmpty()) return@use null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                if (bounds.outWidth < MIN_COVER_DIM || bounds.outHeight < MIN_COVER_DIM) {
                    return@use null
                }

                var sampleSize = 1
                while (bounds.outWidth / sampleSize > MAX_SAVED_DIM || bounds.outHeight / sampleSize > MAX_SAVED_DIM) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: return@use null

                try {
                    val dir = File(context.filesDir, "kept_images").apply { mkdirs() }
                    val outFile = File(dir, "thumb_${UUID.randomUUID()}.jpg")
                    FileOutputStream(outFile).use { stream ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, 86, stream)
                    }
                    "file:${outFile.absolutePath}"
                } finally {
                    decoded.recycle()
                }
            }
        }.onFailure {
            Log.w(TAG, "Failed downloading thumbnail $imageUrl: ${it.message}")
        }.getOrNull()
    }

    private fun extractYouTubeId(url: String): String? {
        for (pattern in YOUTUBE_ID_PATTERNS) {
            val matcher = pattern.matcher(url)
            if (matcher.find()) {
                return matcher.group(1)
            }
        }
        return null
    }

    private fun resolveImageUrl(pageUrl: String, candidate: String): String {
        val trimmed = candidate.trim()
        if (trimmed.isBlank() || trimmed.startsWith("data:", ignoreCase = true)) return ""
        return when {
            trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> runCatching {
                java.net.URI(pageUrl).resolve(trimmed).toString()
            }.getOrDefault("")
        }
    }

    private fun isGenericPlaceholderImage(imageUrl: String): Boolean {
        val lower = imageUrl.lowercase()
        if (lower.isBlank()) return true
        return lower.contains("/rsrc.php") ||
            lower.contains("favicon") ||
            lower.contains("default_profile") ||
            lower.endsWith(".svg") ||
            lower.endsWith(".ico")
    }

    private fun cleanFetchedTitle(raw: String): String {
        val cleaned = raw
            .replace(Regex("\\s+"), " ")
            .trim()
            .removeSuffix(" - YouTube")
            .removeSuffix(" | TikTok")
            .removeSuffix(" | Facebook")
            .removeSuffix(" / X")
            .trim()
        val lower = cleaned.lowercase()
        return if (lower in setOf("instagram", "facebook", "x", "twitter", "tiktok", "youtube", "log in", "login", "sign in")) {
            ""
        } else {
            cleaned.take(120)
        }
    }

    private fun normalizeHttpUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val withScheme = when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> return null
        }
        return runCatching {
            val uri = Uri.parse(withScheme)
            val scheme = uri.scheme?.lowercase()
            if ((scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()) {
                withScheme
            } else {
                null
            }
        }.getOrNull()
    }

    private fun isSafePublicUrl(url: String): Boolean {
        return runCatching {
            val uri = Uri.parse(url)
            val scheme = uri.scheme?.lowercase() ?: return@runCatching false
            if (scheme != "http" && scheme != "https") return@runCatching false
            val host = uri.host?.lowercase() ?: return@runCatching false
            if (host == "localhost" || host.endsWith(".local")) return@runCatching false
            // Block obvious private/loopback IP literals
            val ip = runCatching { InetAddress.getByName(host) }.getOrNull() ?: return@runCatching true
            !(ip.isLoopbackAddress || ip.isSiteLocalAddress || ip.isLinkLocalAddress || ip.isAnyLocalAddress)
        }.getOrDefault(false)
    }

    private fun unescapeHtml(input: String): String {
        var result = input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&#x27;", "'")
            .replace("&#x2F;", "/", ignoreCase = true)
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
        // Decode numeric entities like &#8217; or &#x2019;
        result = Regex("&#(\\d+);").replace(result) { m ->
            val code = m.groupValues[1].toIntOrNull()
            if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else m.value
        }
        result = Regex("&#x([0-9a-fA-F]+);", RegexOption.IGNORE_CASE).replace(result) { m ->
            val code = m.groupValues[1].toIntOrNull(16)
            if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else m.value
        }
        return result
    }
}
