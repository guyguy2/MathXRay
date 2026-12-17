package com.happypuppy.mathx_ray.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guard against hardcoded user-facing copy, raw `Color.Gray` / `Color.DarkGray`
 * literals, and raw `.sp` font-size overrides creeping into UI code.
 */
class StringLiteralGuardTest {

    @Test
    fun `no user-facing string literals in app main sources`() {
        val roots = listOf(
            File("src/main/java"),
            File("../shared/src/commonMain/kotlin"),
        )
        roots.forEach { root ->
            assertTrue("run from the app module directory, missing ${root.absolutePath}", root.isDirectory)
        }

        val violations = roots.asSequence()
            .flatMap { it.walkTopDown() }
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file -> findUserFacingLiterals(file.readText()).map { "${file.path}: $it" } }
            .toList()

        assertEquals(
            "Move these to strings.xml (or extend the allow-list with a reason):\n" +
                violations.joinToString("\n"),
            emptyList<String>(),
            violations,
        )
    }

    @Test
    fun `no Color_Gray or raw fontSize sp overrides outside ui theme`() {
        val root = File("../shared/src/commonMain/kotlin/com/happypuppy/mathx_ray/ui")
        assertTrue("missing ${root.absolutePath}", root.isDirectory)

        val forbidden = listOf(
            Regex("""\bColor\.(Gray|DarkGray|LightGray)\b"""),
            Regex("""\bfontSize\s*=\s*\d+(?:\.\d+)?\.sp\b"""),
        )
        val hits = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && "/ui/theme/" !in it.path.replace('\\', '/') }
            .flatMap { file ->
                val text = file.readText()
                forbidden.flatMap { rx -> rx.findAll(text).map { "${file.path}: ${it.value}" } }
            }
            .toList()

        assertEquals(
            "Use MaterialTheme color/typography tokens instead of raw literals:\n" + hits.joinToString("\n"),
            emptyList<String>(),
            hits,
        )
    }

    @Test
    fun `detector flags text and content description literals`() {
        val source = """
            Text("Hello")
            Text(
                "Wrapped"
            )
            Text(text = "Named")
            Icon(Icons.Rounded.Add, contentDescription = "Add")
            Modifier.semantics { onClick(label = "Do it") { true } }
            CustomAccessibilityAction("Delete") { true }
            label = "Tooling name"
        """.trimIndent()

        assertEquals(
            listOf("Hello", "Wrapped", "Named", "Add", "Do it", "Delete", "Tooling name"),
            findUserFacingLiterals(source),
        )
    }

    @Test
    fun `detector ignores resources, symbols, and allowed animation labels`() {
        val source = """
            Text(stringResource(R.string.app_name))
            Text("+")
            Text("9")
            Text("")
            contentDescription = null
            label = "bounce"
            Log.w("MathXRayApp", "Failed to write setting")
        """.trimIndent()

        assertEquals(emptyList<String>(), findUserFacingLiterals(source))
    }

    private companion object {
        /** Compose animation debug labels (never rendered to users). */
        val ALLOWED_LITERALS = setOf(
            "bounce",
            "bounceY",
            "strikeProgress",
            "proofPlaceBg",
            "proofPlaceBorder",
            "proofPlaceLabel",
            "numericalSpotlightAlpha",
        )

        const val LITERAL = "\"([^\"\\n]*[A-Za-z][^\"\\n]*)\""
        const val TEXT_SINK =
            """(?:\bText\(|\b(?:text|title|description|placeholder|message|actionLabel|onClickLabel|contentDescription|stateDescription|label|supportingText|hint)\s*=)"""
        val PATTERNS = listOf(
            Regex("""\bText\(\s*$LITERAL"""),
            Regex("""\b(?:text|title|description|placeholder|message|actionLabel|onClickLabel|contentDescription|stateDescription|label|supportingText|hint)\s*=\s*$LITERAL"""),
            Regex("""\bonClick\(\s*label\s*=\s*$LITERAL"""),
            Regex("""\bCustomAccessibilityAction\(\s*$LITERAL"""),
            Regex("""$TEXT_SINK\s*if\s*\([^"{}]{0,200}\)\s*$LITERAL"""),
            Regex("""$TEXT_SINK\s*if\b[^{}]{0,300}?\belse\s+$LITERAL"""),
        )

        fun findUserFacingLiterals(source: String): List<String> =
            PATTERNS.flatMap { pattern -> pattern.findAll(source).map { it.groups[1]!!.range.first to it.groupValues[1] } }
                .distinct()
                .sortedBy { it.first }
                .map { it.second }
                .filterNot { it in ALLOWED_LITERALS }
    }
}
