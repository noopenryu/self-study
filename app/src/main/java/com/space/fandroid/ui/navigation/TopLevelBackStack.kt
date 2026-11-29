package com.space.fandroid.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * Multi-stack back stack controller for Navigation 3 following the Common UI pattern.
 * Maintains an independent sub-stack per top-level tab and exposes a flattened [backStack]
 * for [androidx.navigation3.ui.NavDisplay].
 */
class TopLevelBackStack<T : Any>(private val startKey: T) {
    private val topLevelStacks: LinkedHashMap<T, SnapshotStateList<T>> = linkedMapOf(
        startKey to mutableStateListOf(startKey),
    )

    var topLevelKey: T by mutableStateOf(startKey)
        private set

    val backStack: SnapshotStateList<T> = mutableStateListOf(startKey)

    val currentRoute: T?
        get() = backStack.lastOrNull()

    private fun updateBackStack() {
        backStack.apply {
            clear()
            addAll(topLevelStacks.values.flatten())
        }
    }

    fun addTopLevel(key: T) {
        if (key == topLevelKey) {
            val stack = topLevelStacks[key]
            if (stack != null && stack.size > 1) {
                while (stack.size > 1) {
                    stack.removeLastOrNull()
                }
                updateBackStack()
            }
            return
        }

        val existing = topLevelStacks.remove(key)
        if (existing != null) {
            topLevelStacks[key] = existing
        } else {
            topLevelStacks[key] = mutableStateListOf(key)
        }
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        val currentStack = topLevelStacks[topLevelKey]
        if (currentStack == null) {
            topLevelStacks[topLevelKey] = mutableStateListOf(topLevelKey, key)
        } else {
            currentStack.add(key)
        }
        updateBackStack()
    }

    fun removeLast() {
        if (backStack.size <= 1) return
        val currentStack = topLevelStacks[topLevelKey]
        val removedKey = currentStack?.removeLastOrNull()
        if (removedKey == topLevelKey || currentStack.isNullOrEmpty()) {
            topLevelStacks.remove(topLevelKey)
        }
        if (topLevelStacks.isEmpty()) {
            topLevelStacks[startKey] = mutableStateListOf(startKey)
        }
        topLevelKey = topLevelStacks.keys.last()
        updateBackStack()
    }
}
