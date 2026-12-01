package io.github.davshn.narsil

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinksTest {
    @Test
    fun claudeStaysInTheApp() {
        assertTrue(Links.isClaude("https://claude.ai/code"))
        assertTrue(Links.isInApp("https://claude.ai/login"))
        assertTrue(Links.isInApp("https://challenges.cloudflare.com/turnstile"))
    }

    @Test
    fun tellsTheSignInsThatRefuseAnEmbeddedBrowser() {
        assertTrue(Links.isOutsideSignIn("https://accounts.google.com/o/oauth2/v2/auth?client_id=x"))
        assertTrue(Links.isOutsideSignIn("https://appleid.apple.com/auth/authorize"))
        assertFalse(Links.isOutsideSignIn("https://claude.ai/login"))
        assertFalse(Links.isOutsideSignIn("https://github.com/login"))
        assertFalse(Links.isOutsideSignIn(null))
    }

    @Test
    fun everythingElseGoesOut() {
        assertFalse(Links.isClaude("http://claude.ai/code"))
        assertFalse(Links.isClaude("https://claude.ai.evil.example/"))
        assertFalse(Links.isInApp("https://accounts.google.com/o/oauth2"))
        assertFalse(Links.isInApp("https://github.com/davshn"))
        assertFalse(Links.isInApp("not a url"))
    }

    @Test
    fun tellsNarsilsOwnArt() {
        val assets = "https://raw.githubusercontent.com/davshn/narsil-pet/main/assets/"
        assertTrue(Links.isArt(assets + "parada-oscuro.png"))
        assertTrue(Links.isArt(assets + "etapa2/trabajando-claro.png"))
        assertFalse(Links.isArt(assets + "../../../../other/repo/main/a.png"))
        assertFalse(Links.isArt(assets + "etapa2/"))
        assertFalse(Links.isArt("https://example.com/a.png"))
        assertFalse(Links.isArt(null))
    }

    @Test
    fun tellsAnHttpsAddress() {
        assertTrue(Links.isHttps("https://github.com/x"))
        assertFalse(Links.isHttps("http://github.com/x"))
        assertFalse(Links.isHttps("tel:123"))
        assertFalse(Links.isHttps("https:///nohost"))
    }
}
