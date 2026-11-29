package com.space.fandroid.data.seed

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNames
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class WikiSeedPayload(
    @JsonNames("seed_version")
    val seedVersion: Int,
    val subjects: List<SeedSubject> = emptyList(),
    val categories: List<SeedCategory> = emptyList(),
    @JsonNames("roadmap_sections")
    val roadmapSections: List<SeedRoadmapSection> = emptyList(),
    val articles: List<SeedArticle> = emptyList(),
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SeedSubject(
    val id: String,
    val name: String,
    val subtitle: String = "",
    @JsonNames("icon_key")
    val iconKey: String = "school",
    @JsonNames("accent_color_hex")
    val accentColorHex: String = "#2B59C3",
    @JsonNames("sort_order")
    val sortOrder: Int = 0,
    @JsonNames("is_available")
    val isAvailable: Boolean = true,
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SeedCategory(
    val id: String,
    @JsonNames("subject_id")
    val subjectId: String = "dsa",
    val name: String,
    @JsonNames("group_name")
    val groupName: String = "",
    @JsonNames("sort_order")
    val sortOrder: Int = 0,
    @JsonNames("icon_key")
    val iconKey: String = "category",
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SeedRoadmapSection(
    val id: String,
    @JsonNames("subject_id")
    val subjectId: String = "dsa",
    val title: String,
    val subtitle: String = "",
    @JsonNames("sort_order")
    val sortOrder: Int = 0,
    @JsonNames("article_slugs")
    val articleSlugs: List<String> = emptyList(),
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SeedArticle(
    val slug: String,
    @JsonNames("subject_id")
    val subjectId: String = "dsa",
    val title: String,
    @JsonNames("title_normalized")
    val titleNormalized: String = "",
    val summary: String = "",
    @JsonNames("category_id")
    val categoryId: String,
    val level: String = "",
    val era: String = "",
    val mathematician: String = "",
    val difficulty: Int = 1,
    @JsonNames("reading_minutes")
    val readingMinutes: Int = 5,
    @Serializable(with = FlexibleTagsSerializer::class)
    val tags: List<String> = emptyList(),
    val toc: List<SeedTocHeading> = emptyList(),
    @JsonNames("plain_text_normalized")
    val plainTextNormalized: String = "",
    @JsonNames("html_asset_path")
    val htmlAssetPath: String = "",
    @JsonNames("sort_order")
    val sortOrder: Int = 0,
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SeedTocHeading(
    val id: String,
    @JsonNames("title")
    val text: String = "",
    val level: Int,
)

object FlexibleTagsSerializer : KSerializer<List<String>> {
    private val delegate = ListSerializer(String.serializer())
    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: List<String>) {
        delegate.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): List<String> {
        val jsonDecoder = decoder as? JsonDecoder ?: return delegate.deserialize(decoder)
        return when (val element = jsonDecoder.decodeJsonElement()) {
            is JsonArray -> element.mapNotNull { item ->
                (item as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            }
            is JsonPrimitive -> element.contentOrNull
                ?.split(',', ';')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            else -> emptyList()
        }
    }
}
