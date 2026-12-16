package com.plhery.peekdeliverytracker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.VectorDrawable
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** PAQT launcher icon: a parcel mark on charcoal, with a monochrome version for themed icons. */
@RunWith(AndroidJUnit4::class)
class AppIconTest {
    private val app = ApplicationProvider.getApplicationContext<Context>()

    private fun icon() = app.getDrawable(app.applicationInfo.icon) as AdaptiveIconDrawable

    @Test
    @Config(sdk = [31, 33])
    fun itIsAdaptiveWithTheCharcoalBackgroundAndThePaqtMarkForThemedIcons() {
        assertEquals(R.mipmap.ic_launcher, app.applicationInfo.icon)
        val icon = icon()
        assertEquals(app.getColor(R.color.mark_ink), (icon.background as ColorDrawable).color)
        assertTrue("${icon.foreground}", icon.foreground is VectorDrawable)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            assertTrue("${icon.monochrome}", icon.monochrome is VectorDrawable)
        }
    }

    /** ApplicationInfo keeps the round icon out of its public fields, so the manifest is read as written. */
    @Test
    fun roundLaunchersShowTheSameIcon() {
        val manifest = File(System.getProperty("user.dir")).resolve("src/main/AndroidManifest.xml")
        val application = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
            .parse(manifest).getElementsByTagName("application").item(0) as org.w3c.dom.Element
        fun attribute(name: String) = application.getAttributeNS("http://schemas.android.com/apk/res/android", name)
        assertEquals("@mipmap/ic_launcher", attribute("icon"))
        assertEquals("@mipmap/ic_launcher", attribute("roundIcon"))
    }

    @Test
    @Config(sdk = [33])
    fun themedIconHasAVisibleMonochromeMark() {
        val monochrome = icon().monochrome
        assertTrue("The launcher must provide a monochrome layer", monochrome is VectorDrawable)
        val pixels = draw(listOf(monochrome!!), canvasSide = 108, inset = 0, side = 108)
        assertTrue("The monochrome PAQT mark must be visible", pixels.count { it ushr 24 != 0 } > 100)
    }

    /** Draws the given icon layers into a bitmap, preserving the requested inset and canvas size. */
    private fun draw(layers: List<Drawable>, canvasSide: Int, inset: Int, side: Int): IntArray {
        val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(-inset.toFloat(), -inset.toFloat())
        for (layer in layers) {
            layer.setBounds(0, 0, canvasSide, canvasSide)
            layer.draw(canvas)
        }
        return IntArray(side * side).also { bitmap.getPixels(it, 0, side, 0, 0, side, side) }
    }
}
