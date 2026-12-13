package com.example.evently.data.model

object Categories {

    const val ALL = "All"
    const val MUSIC = "Music"
    const val SPORTS = "Sports"
    const val TECHNOLOGY = "Technology"
    const val BUSINESS = "Business"
    const val ART = "Art"
    const val FOOD = "Food"
    const val EDUCATION = "Education"
    const val OTHER = "Other"

    val all: List<String> = listOf(MUSIC, SPORTS, TECHNOLOGY, BUSINESS, ART, FOOD, EDUCATION, OTHER)

    fun normalise(value: String?): String = if (value != null && all.contains(value)) value else OTHER
}
