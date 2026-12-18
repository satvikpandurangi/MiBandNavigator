package com.satvik.mibandnavigator

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationParserTest {
    private val parser = NavigationParser()

    @Test
    fun keepsExistingDotMatrixPayloadFields() {
        val result = parser.parseMapsData(
            title = "150 m",
            text = "Turn left onto Main Road",
            subText = "10 min • 4.5 km",
            textLines = null
        )

        assertEquals(NavData("150 m", "Main Road", NavDirection.LEFT, "10 min", "4.5 km"), result)
    }

    @Test
    fun recognizesCommonMapsManeuverPhrases() {
        val cases = mapOf(
            "Keep left at the fork" to NavDirection.SLIGHT_LEFT,
            "Bear right" to NavDirection.SLIGHT_RIGHT,
            "Head north on Main Road" to NavDirection.STRAIGHT,
            "Continue on Ring Road" to NavDirection.STRAIGHT,
            "Make a U-turn" to NavDirection.UTURN,
            "Take the second exit at the roundabout" to NavDirection.ROUNDABOUT
        )

        cases.forEach { (instruction, expected) ->
            val result = parser.parseMapsData("150 m", instruction, "", null)
            assertEquals(instruction, expected, result.direction)
        }
    }

    @Test
    fun fallsBackToExpandedNotificationLines() {
        val result = parser.parseMapsData(
            title = "Navigation",
            text = "",
            subText = "",
            textLines = arrayOf("In 300 m", "Turn right onto Market Road")
        )

        assertEquals(NavDirection.RIGHT, result.direction)
    }
    @Test
    fun recognizesVietnameseDirectionsInMapsNotifications() {
        val cases = mapOf(
            "Chuẩn bị rẽ trái" to NavDirection.LEFT,
            "Rẽ gấp sang phải vào đường A" to NavDirection.RIGHT,
            "Chếch về bên trái" to NavDirection.SLIGHT_LEFT,
            "Giữ làn đường bên phải" to NavDirection.SLIGHT_RIGHT,
            "Đi về phía đông bắc" to NavDirection.STRAIGHT,
            "Đi theo hướng đông bắc" to NavDirection.STRAIGHT,
            "Quay đầu xe" to NavDirection.UTURN,
            "Tại vòng xuyến, đi theo lối ra thứ hai" to NavDirection.ROUNDABOUT,
            "Đi theo lối ra thứ hai tại vòng xoay" to NavDirection.ROUNDABOUT
        )

        cases.forEach { (instruction, expected) ->
            val result = parser.parseMapsData("150 m", instruction, "", null)
            assertEquals(instruction, expected, result.direction)
        }
    }

    @Test
    fun recognizesVietnameseInTitlesAndExpandedNotifications() {
        val fromTitle = parser.parseMapsData("Rẽ phải", "Đường A", "", null)
        val instruction = java.text.Normalizer.normalize(
            "Sau 300 m, rẽ nhẹ sang trái",
            java.text.Normalizer.Form.NFD
        )
        val fromExpanded = parser.parseMapsData("150 m", "", "", arrayOf(instruction))

        assertEquals(NavDirection.RIGHT, fromTitle.direction)
        assertEquals(NavDirection.SLIGHT_LEFT, fromExpanded.direction)
    }

    @Test
    fun doesNotUseVietnameseDirectionWordsInsideStreetNames() {
        val result = parser.parseMapsData("Đi thẳng", "Đường Vòng Xoay", "", null)
        val unrelated = parser.parseMapsData("150 m", "Đường Phải Lòng", "", null)

        assertEquals(NavDirection.STRAIGHT, result.direction)
        assertEquals(NavDirection.UNKNOWN, unrelated.direction)
    }
}
