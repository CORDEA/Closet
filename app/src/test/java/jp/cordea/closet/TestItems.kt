package jp.cordea.closet

import jp.cordea.closet.data.Item
import jp.cordea.closet.data.ItemType
import java.util.Date

/** A real (not mocked) item with every measurement at 0. */
fun testItem(
    id: String = "1",
    type: ItemType = ItemType.TOPS,
    title: String = "title",
    tags: List<String> = emptyList(),
    bust: Float = 0f,
    length: Float = 0f
) = Item(
    id = id,
    type = type,
    createdAt = Date(1000),
    updatedAt = Date(2000),
    imagePath = "",
    material = "",
    title = title,
    description = "",
    size = "",
    bust = bust,
    length = length,
    height = 0f,
    width = 0f,
    depth = 0f,
    waist = 0f,
    hip = 0f,
    sleeveLength = 0f,
    shoulderWidth = 0f,
    neckSize = 0f,
    inseam = 0f,
    rise = 0f,
    legOpening = 0f,
    knee = 0f,
    thigh = 0f,
    headCircumference = 0f,
    tags = tags
)
