import com.maxrave.domain.data.model.lyrics.*
fun main() {
    fun enabled(saved: String?) = LyricsSourceOrder.read(saved, "youtube", false).filter { it.enabled }.map { it.source }
    check(enabled(null) == listOf(LyricsSource.YOUTUBE))
    check(enabled("") == listOf(LyricsSource.YOUTUBE))
    check(enabled("lrclib:1,youtube:0") == listOf(LyricsSource.LRCLIB))
    check(enabled("youtube:0").isEmpty())
    println("Lyrics defaults and opt-in checks passed")
}
