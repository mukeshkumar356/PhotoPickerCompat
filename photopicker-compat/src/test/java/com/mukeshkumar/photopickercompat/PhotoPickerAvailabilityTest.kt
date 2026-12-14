package com.mukeshkumar.photopickercompat

import android.content.Intent
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * On API 33+, the Photo Picker ships in the OS itself, so both contracts should
 * route straight to it (`MediaStore.ACTION_PICK_IMAGES`) instead of the
 * `ACTION_OPEN_DOCUMENT` fallback used on older API levels.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PhotoPickerAvailabilityTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun `single picker uses the real Photo Picker action on API 33+`() {
        val contract = SinglePickerContract(context)
        val intent = contract.createIntent(context, PickerMediaType.IMAGE_ONLY)
        assertEquals("android.provider.action.PICK_IMAGES", intent.action)
    }

    @Test
    fun `multi picker uses the real Photo Picker action on API 33+`() {
        val contract = MultiPickerContract(context)
        val intent = contract.createIntent(context, PickerMediaType.IMAGE_ONLY to 5)
        assertEquals("android.provider.action.PICK_IMAGES", intent.action)
    }

    @Test
    fun `multi picker clamps an oversized maxItems to the system limit instead of throwing`() {
        // AndroidX's PickMultipleVisualMedia throws IllegalArgumentException when
        // maxItems exceeds MediaStore.getPickImagesMaxLimit() on API 33+; the
        // contract must clamp so "a lot" means "as many as allowed".
        val contract = MultiPickerContract(context)
        val intent = contract.createIntent(context, PickerMediaType.IMAGE_ONLY to Int.MAX_VALUE)
        assertEquals(
            MediaStore.getPickImagesMaxLimit(),
            intent.getIntExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, -1)
        )
    }

    @Test
    fun `multi picker passes through a maxItems below the system limit unchanged`() {
        val contract = MultiPickerContract(context)
        val intent = contract.createIntent(context, PickerMediaType.IMAGE_ONLY to 5)
        assertEquals(5, intent.getIntExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, -1))
    }
}
