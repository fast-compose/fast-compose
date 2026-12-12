package ma7moud3ly.fast.compose.interpreter

import kotlinx.coroutines.test.runTest
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals

/** Preview data built like nowinandroid's `UserNewsResourcePreviewParameterProvider` (P100). */
class PreviewDataTest {

    private val files = mapOf(
        "model/Topic.kt" to """
            package app.model

            data class Topic(val id: String, val name: String)

            data class FollowableTopic(val topic: Topic, val isFollowed: Boolean)

            data class NewsResource(val id: String, val topics: List<Topic>)

            data class UserData(val followedTopics: Set<String>)
        """.trimIndent(),
        "model/UserNewsResource.kt" to """
            package app.model

            data class UserNewsResource internal constructor(
                val id: String,
                val followableTopics: List<FollowableTopic>,
            ) {
                constructor(newsResource: NewsResource, userData: UserData) : this(
                    id = newsResource.id,
                    followableTopics = newsResource.topics.map { topic ->
                        FollowableTopic(
                            topic = topic,
                            isFollowed = topic.id in userData.followedTopics,
                        )
                    },
                )
            }
        """.trimIndent(),
        "ui/PreviewData.kt" to """
            package app.ui

            import androidx.compose.ui.tooling.preview.PreviewParameterProvider
            import app.model.NewsResource
            import app.model.Topic
            import app.model.UserData
            import app.model.UserNewsResource
            import app.ui.PreviewParameterData.newsResources

            class UserNewsResourcePreviewParameterProvider : PreviewParameterProvider<List<UserNewsResource>> {
                override val values: Sequence<List<UserNewsResource>> = sequenceOf(newsResources)
            }

            object PreviewParameterData {
                private val userData: UserData = UserData(followedTopics = emptySet())

                val topics = listOf(Topic(id = "2", name = "Headlines"), Topic(id = "3", name = "UI"), Topic(id = "4", name = "Testing"))

                val newsResources = listOf(
                    UserNewsResource(newsResource = NewsResource(id = "1", topics = listOf(topics[2])), userData = userData),
                    UserNewsResource(newsResource = NewsResource(id = "2", topics = topics.take(2)), userData = userData),
                )
            }
        """.trimIndent(),
    )

    private val provider = SourceProvider { packageName, name ->
        files.entries.firstOrNull { (path, text) ->
            KotlinParser.parse(text, path).program.packageName == packageName &&
                Regex("""(fun|class|object|val|var) (\w+\.)?$name\b(?!\.)""").containsMatchIn(text)
        }?.let { SourceFile(it.key, it.value) }
    }

    @Test
    fun topicsFromProviderData() = runTest {
        val code = """
            package app.feature

            import app.model.UserNewsResource
            import app.ui.UserNewsResourcePreviewParameterProvider

            fun test(): Any? {
                val userNewsResources: List<UserNewsResource> = UserNewsResourcePreviewParameterProvider().values.first()
                val topics = userNewsResources.flatMap { news -> news.followableTopics }
                    .distinctBy { it.topic.id }
                return listOf(topics is List<*>, topics.map { it.topic.name })
            }
        """.trimIndent()
        val main = KotlinParser.parse(code, "Main.kt").program
        val loaded = SourceLoader(provider).load(main)
        val errors = mutableListOf<String>()
        val result = Interpreter(main, Registry(), onError = { if (!it.isWarning) errors += it.toString() }, dependencies = loaded.dependencies).call("test")
        assertEquals(emptyList(), loaded.missing.map { it.toString() })
        assertEquals(emptyList(), errors)
        assertEquals(listOf(true, listOf("Testing", "Headlines", "UI")), result)
    }
}
