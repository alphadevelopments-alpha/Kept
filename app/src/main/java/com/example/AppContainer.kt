package com.example

import android.content.Context
import com.example.data.ai.GeminiBookmarkAnalyzer
import com.example.data.local.KeptDatabase
import com.example.data.repository.KeptRepository

class AppContainer(context: Context) {
    private val database: KeptDatabase = KeptDatabase.getInstance(context)
    private val analyzer: GeminiBookmarkAnalyzer = GeminiBookmarkAnalyzer()

    val repository: KeptRepository = KeptRepository(
        context = context.applicationContext,
        bookmarkDao = database.bookmarkDao(),
        mealPlanDao = database.mealPlanDao(),
        groceryDao = database.groceryDao(),
        aiAnalyzer = analyzer
    )
}
