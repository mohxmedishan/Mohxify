package com.mohx.mohxify

import org.junit.Assert.assertEquals
import org.junit.Test

class ReplacementEngineTest {
    @Test fun freshDictionaryHasExpectedShortcutDirection() {
        val rules = LoadoutStore.defaults().first().rules
        assertEquals("what", ReplacementEngine.replaceWord("wt", rules))
        assertEquals("just", ReplacementEngine.replaceWord("js", rules))
        assertEquals("because", ReplacementEngine.replaceWord("bcs", rules))
    }

    @Test fun matchingIsCaseInsensitive() {
        assertEquals("thou", ReplacementEngine.replaceWord("you", listOf(Rule("You", "thou"))))
    }

    @Test fun titleCaseIsPreserved() {
        assertEquals("Thou", ReplacementEngine.replaceWord("You", listOf(Rule("you", "thou"))))
    }

    @Test fun allCapsIsPreserved() {
        assertEquals("THOU ART", ReplacementEngine.replaceWord("YOU", listOf(Rule("you", "thou art"))))
    }

    @Test fun alternativesKeepConfiguredOrderAndRemoveDuplicateTargets() {
        val rules = listOf(
            Rule("hello", "hi"),
            Rule("HELLO", "hey"),
            Rule("hello", "HI")
        )
        assertEquals(listOf("hi", "hey"), ReplacementEngine.alternatives("hello", rules))
    }

    @Test fun completedWordSeparatorTriggersOnPlainInsertion() {
        assertEquals(true, ReplacementEngine.isCompletedWordSeparator("what", "what "))
    }

    @Test fun completedWordSeparatorTriggersWhenGboardCommitsComposingText() {
        assertEquals(true, ReplacementEngine.isCompletedWordSeparator("wha", "what "))
    }

    @Test fun completedWordSeparatorTriggersForFirstWordInBlankField() {
        assertEquals(true, ReplacementEngine.isCompletedWordSeparator("", "what "))
    }

    @Test fun completedWordSeparatorRejectsAnAlreadyPresentSeparator() {
        assertEquals(false, ReplacementEngine.isCompletedWordSeparator("what ", "what  "))
    }

    @Test fun completedWordSeparatorRejectsEditsWithoutTrailingWhitespace() {
        assertEquals(false, ReplacementEngine.isCompletedWordSeparator("what", "whats"))
    }

    @Test fun completedWordSeparatorRejectsUnknownPreviousText() {
        assertEquals(false, ReplacementEngine.isCompletedWordSeparator(null, "what "))
    }

    @Test fun unmatchedWordsRemainUnchanged() {
        assertEquals("friend", ReplacementEngine.replaceWord("friend", listOf(Rule("hello", "hi"))))
    }

    @Test fun tokenReplacementPreservesLeadingAndTrailingPunctuation() {
        assertEquals("(wt),", ReplacementEngine.replaceTokenPreservingAffixes("(what),", "wt"))
        assertEquals("\"wt\"!", ReplacementEngine.replaceTokenPreservingAffixes("\"what\"!", "wt"))
    }

    @Test fun tokenReplacementLeavesPunctuationOnlyTokensAlone() {
        assertEquals("...", ReplacementEngine.replaceTokenPreservingAffixes("...", "wt"))
    }

    @Test fun pairOverloadRemainsAvailable() {
        assertEquals("hi", ReplacementEngine.replaceWord("hello", listOf("hello" to "hi")))
    }
}
