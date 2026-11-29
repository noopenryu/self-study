package com.space.fandroid

import com.space.fandroid.data.text.ParsedWikiLink
import com.space.fandroid.data.text.WikiLinkResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WikiLinkResolverTest {
    @Test
    fun parseVnoiUri_parsesBasicSlugAndAnchor() {
        assertEquals(
            ParsedWikiLink(slug = "algo/dp/knapsack", anchor = null),
            WikiLinkResolver.parseVnoiUri("vnoi://article/algo/dp/knapsack"),
        )
        assertEquals(
            ParsedWikiLink(slug = "algo/dp/knapsack", anchor = "cai-dat"),
            WikiLinkResolver.parseVnoiUri("vnoi://article/algo/dp/knapsack#cai-dat"),
        )
    }

    @Test
    fun parseArticleUri_parsesSelfStudyAndLegacyUris() {
        assertEquals(
            ParsedWikiLink(slug = "math/thcs/pythagorean-theorem", anchor = null),
            WikiLinkResolver.parseArticleUri("selfstudy://article/math/thcs/pythagorean-theorem"),
        )
        assertEquals(
            ParsedWikiLink(slug = "math/thpt/calculus-newton-leibniz", anchor = "dao-ham"),
            WikiLinkResolver.parseArticleUri("selfstudy://article/math/thpt/calculus-newton-leibniz#dao-ham"),
        )
    }

    @Test
    fun parseVnoiUri_decodesPercentEncodingAndStripsPrefixAndMd() {
        assertEquals(
            ParsedWikiLink(slug = "algo/graph/shortest path", anchor = "cài đặt"),
            WikiLinkResolver.parseVnoiUri("vnoi://article//algo/graph/shortest%20path.md#c%C3%A0i%20%C4%91%E1%BA%B7t"),
        )
        assertEquals(
            ParsedWikiLink(slug = "translate/topcoder/dp", anchor = null),
            WikiLinkResolver.parseVnoiUri("vnoi://article/translate/topcoder/dp.md#"),
        )
    }

    @Test
    fun parseVnoiUri_rejectsInvalidOrExternalUris() {
        assertNull(WikiLinkResolver.parseVnoiUri("https://wiki.vnoi.info/algo/dp"))
        assertNull(WikiLinkResolver.parseVnoiUri("vnoi://category/dp"))
        assertNull(WikiLinkResolver.parseVnoiUri("selfstudy://category/math"))
        assertNull(WikiLinkResolver.parseVnoiUri("vnoi://article/"))
        assertNull(WikiLinkResolver.parseVnoiUri("selfstudy://article/.md"))
        assertNull(WikiLinkResolver.parseVnoiUri(""))
    }
}
