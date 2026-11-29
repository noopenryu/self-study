package com.space.fandroid

import com.space.fandroid.data.text.VietnameseNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VietnameseNormalizerTest {
    @Test
    fun normalize_stripsVietnameseDiacriticsAndSpecialD() {
        assertEquals("quy hoach dong", VietnameseNormalizer.normalize("Quy hoạch động"))
        assertEquals("duong di ngan nhat", VietnameseNormalizer.normalize("Đường đi ngắn nhất"))
        assertEquals("cay phan doan segment tree", VietnameseNormalizer.normalize("Cây phân đoạn (Segment Tree)"))
        assertEquals("a a a d d b c", VietnameseNormalizer.normalize("  À, Á! Ậ? Đ—đ  B   C "))
    }

    @Test
    fun normalize_handlesEmptyAndPunctuationOnly() {
        assertEquals("", VietnameseNormalizer.normalize(""))
        assertEquals("", VietnameseNormalizer.normalize("   --- !!!   "))
    }

    @Test
    fun toFtsQuery_buildsPrefixTokens() {
        assertEquals("quy* hoach* dong*", VietnameseNormalizer.toFtsQuery("Quy hoạch động"))
        assertEquals("dijkstra* c*", VietnameseNormalizer.toFtsQuery("Dijkstra (C++)"))
        assertEquals("dp* 101*", VietnameseNormalizer.toFtsQuery("  DP   101 "))
    }

    @Test
    fun toFtsQuery_returnsNullWhenNoAlphanumericTokens() {
        assertNull(VietnameseNormalizer.toFtsQuery(""))
        assertNull(VietnameseNormalizer.toFtsQuery("   "))
        assertNull(VietnameseNormalizer.toFtsQuery("... --- ???"))
    }
}
