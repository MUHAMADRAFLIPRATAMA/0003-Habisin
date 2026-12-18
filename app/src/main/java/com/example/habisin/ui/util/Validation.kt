package com.example.habisin.ui.util

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.habisin.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Field yang dapat memiliki pesan validasi tersendiri. */
enum class ValidationField {
    NAME,
    EMAIL,
    PASSWORD,
    CONFIRM_PASSWORD,
    AGREEMENT,
    DESCRIPTION,
    FOOD_TYPE,
    NORMAL_PRICE,
    DISCOUNT_PRICE,
    STOCK,
    CONSUME_BY,
    STORAGE,
    IMAGE,
    QUANTITY,
    RATING,
    COMMENT,
    NOTE,
    MESSAGE,
}

/** Hasil validasi yang dapat dipakai UI maupun ViewModel. */
data class ValidationResult(
    val errors: Map<ValidationField, UiText> = emptyMap(),
) {
    val isValid: Boolean get() = errors.isEmpty()
    val message: UiText? get() = errors.values.firstOrNull()

    fun error(field: ValidationField): UiText? = errors[field]

    companion object {
        fun of(vararg errors: Pair<ValidationField, UiText?>): ValidationResult =
            ValidationResult(
                errors.mapNotNull { (field, error) ->
                    error?.let { field to it }
                }.toMap(),
            )
    }
}

/** Membuat validator dengan batas aturan dari resource aplikasi. */
@Composable
fun rememberValidation(): Validation {
    val resources = LocalContext.current.resources
    return remember(resources) { Validation(resources) }
}

/**
 * Aturan validasi terpusat.
 *
 * Batas angka, format, MIME, dan pesan berasal dari resource. Validator ini tidak
 * menampilkan UI; pemanggil cukup membaca [ValidationResult.message] atau error
 * per [ValidationField].
 */
class Validation(resources: Resources) {
    val passwordMinLength: Int = resources.getInteger(R.integer.validation_password_min_length)
    val aiMaxLength: Int = resources.getInteger(R.integer.validation_ai_max_length)
    val reviewCommentMaxLength: Int = resources.getInteger(R.integer.validation_review_comment_max_length)
    val favoriteNoteMaxLength: Int = resources.getInteger(R.integer.validation_favorite_note_max_length)
    val ratingMin: Int = resources.getInteger(R.integer.validation_rating_min)
    val ratingMax: Int = resources.getInteger(R.integer.validation_rating_max)
    val quantityMin: Int = resources.getInteger(R.integer.validation_quantity_min)
    val defaultMaxQuantity: Int = resources.getInteger(R.integer.validation_default_max_quantity)

    private val authNameMinLength = resources.getInteger(R.integer.validation_auth_name_min_length)
    private val authNameMaxLength = resources.getInteger(R.integer.validation_auth_name_max_length)
    private val productNameMinLength = resources.getInteger(R.integer.validation_product_name_min_length)
    private val productNameMaxLength = resources.getInteger(R.integer.validation_product_name_max_length)
    private val productDescriptionMaxLength = resources.getInteger(R.integer.validation_product_description_max_length)
    private val productTypeMaxLength = resources.getInteger(R.integer.validation_product_type_max_length)
    private val priceMin = resources.getInteger(R.integer.validation_price_min)
    private val stockMin = resources.getInteger(R.integer.validation_stock_min)
    private val stockMax = resources.getInteger(R.integer.validation_stock_max)
    private val idMin = resources.getInteger(R.integer.validation_id_min)
    private val productImageMaxBytes = resources.getInteger(R.integer.validation_product_image_max_bytes)
    private val profileImageMaxBytes = resources.getInteger(R.integer.validation_profile_image_max_bytes)
    private val imageMimeTypes = resources.getStringArray(R.array.validation_image_mime_types).toSet()
    private val storageValues = resources.getStringArray(R.array.validation_storage_values).toSet()
    private val orderStatuses = resources.getStringArray(R.array.validation_order_statuses).toSet()
    private val expiryFormat = resources.getString(R.string.validation_expiry_format)
    private val expiryInputFormats = listOf(
        resources.getString(R.string.validation_expiry_input_datetime),
        resources.getString(R.string.validation_expiry_input_datetime_second),
    )
    private val expiryZoneSuffix = Regex("(Z|[+-]\\d{2}:?\\d{2})$")
    private val expiryFractionSuffix = Regex("\\.\\d+$")

    fun login(email: String, password: String): ValidationResult =
        ValidationResult.of(
            ValidationField.EMAIL to emailError(email),
            ValidationField.PASSWORD to requiredError(password),
        )

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        agreed: Boolean,
    ): ValidationResult =
        ValidationResult.of(
            ValidationField.NAME to nameError(name, authNameMinLength, authNameMaxLength),
            ValidationField.EMAIL to emailError(email),
            ValidationField.PASSWORD to passwordError(password),
            ValidationField.CONFIRM_PASSWORD to confirmPasswordError(password, confirmPassword),
            ValidationField.AGREEMENT to if (agreed) null else UiText.Res(R.string.agreement_required),
        )

    fun product(
        name: String,
        description: String,
        normalPrice: Int?,
        discountPrice: Int?,
        stock: Int?,
        foodType: String,
        consumeBy: String?,
        storage: String,
    ): ValidationResult =
        ValidationResult.of(
            ValidationField.NAME to nameError(name, productNameMinLength, productNameMaxLength),
            ValidationField.DESCRIPTION to descriptionError(description),
            ValidationField.FOOD_TYPE to foodTypeError(foodType),
            ValidationField.NORMAL_PRICE to positivePriceError(normalPrice),
            ValidationField.DISCOUNT_PRICE to discountPriceError(discountPrice, normalPrice),
            ValidationField.STOCK to stockError(stock),
            ValidationField.CONSUME_BY to expiryError(consumeBy),
            ValidationField.STORAGE to storageError(storage),
        )

    fun priceSuggestion(name: String, normalPrice: Int, consumeBy: String?): ValidationResult =
        ValidationResult.of(
            ValidationField.NAME to nameError(name, productNameMinLength, productNameMaxLength),
            ValidationField.NORMAL_PRICE to positivePriceError(normalPrice),
            ValidationField.CONSUME_BY to expiryError(consumeBy),
        )

    fun productDescription(name: String, foodType: String): ValidationResult =
        ValidationResult.of(
            ValidationField.NAME to nameError(name, productNameMinLength, productNameMaxLength),
            ValidationField.FOOD_TYPE to foodTypeError(foodType),
        )

    /** Mengembalikan timestamp ke format yang diterima backend. */
    fun normalizeExpiry(value: String?): String? {
        if (value.isNullOrBlank()) return null
        val input = value.trim()
        val parsed = parseExpiry(input) ?: return input
        return SimpleDateFormat(expiryFormat, Locale.US).format(parsed)
    }

    fun productImage(mimeType: String?, bytes: ByteArray?): ValidationResult =
        imageResult(mimeType, bytes, productImageMaxBytes)

    fun profileImage(mimeType: String?, bytes: ByteArray?): ValidationResult =
        imageResult(mimeType, bytes, profileImageMaxBytes)

    fun aiMessage(text: String): ValidationResult =
        ValidationResult.of(
            ValidationField.MESSAGE to when {
                text.isBlank() -> UiText.Res(R.string.validation_required)
                text.length > aiMaxLength -> UiText.Res(R.string.validation_ai_max, listOf(aiMaxLength))
                else -> null
            },
        )

    fun review(rating: Int, comment: String): ValidationResult =
        ValidationResult.of(
            ValidationField.RATING to if (rating in ratingMin..ratingMax) {
                null
            } else {
                UiText.Res(R.string.validation_rating_invalid, listOf(ratingMin, ratingMax))
            },
            ValidationField.COMMENT to if (comment.length > reviewCommentMaxLength) {
                UiText.Res(R.string.validation_comment_max, listOf(reviewCommentMaxLength))
            } else {
                null
            },
        )

    fun favoriteNote(note: String): ValidationResult =
        ValidationResult.of(
            ValidationField.NOTE to if (note.length > favoriteNoteMaxLength) {
                UiText.Res(R.string.validation_note_max, listOf(favoriteNoteMaxLength))
            } else {
                null
            },
        )

    fun quantity(quantity: Int, stock: Int): ValidationResult =
        ValidationResult.of(
            ValidationField.QUANTITY to when {
                quantity < quantityMin -> UiText.Res(R.string.validation_quantity_min, listOf(quantityMin))
                quantity > stock -> UiText.Res(R.string.validation_quantity_stock)
                else -> null
            },
        )

    fun id(value: Long): ValidationResult =
        ValidationResult.of(
            ValidationField.MESSAGE to if (value >= idMin) null else UiText.Res(R.string.validation_id_invalid),
        )

    fun orderStatus(status: String): ValidationResult =
        ValidationResult.of(
            ValidationField.MESSAGE to if (status in orderStatuses) {
                null
            } else {
                UiText.Res(R.string.validation_status_invalid)
            },
        )

    private fun emailError(email: String): UiText? = when {
        email.isBlank() -> UiText.Res(R.string.validation_required)
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> UiText.Res(R.string.validation_email_invalid)
        else -> null
    }

    private fun requiredError(value: String): UiText? =
        if (value.isBlank()) UiText.Res(R.string.validation_required) else null

    private fun nameError(value: String, minLength: Int, maxLength: Int): UiText? = when {
        value.isBlank() -> UiText.Res(R.string.validation_required)
        value.trim().length < minLength -> UiText.Res(R.string.validation_name_min, listOf(minLength))
        value.trim().length > maxLength -> UiText.Res(R.string.validation_name_max, listOf(maxLength))
        else -> null
    }

    private fun passwordError(password: String): UiText? = when {
        password.isBlank() -> UiText.Res(R.string.validation_required)
        password.length < passwordMinLength -> UiText.Res(R.string.validation_password_min, listOf(passwordMinLength))
        else -> null
    }

    private fun confirmPasswordError(password: String, confirmation: String): UiText? = when {
        confirmation.isBlank() -> UiText.Res(R.string.validation_confirm_required)
        confirmation != password -> UiText.Res(R.string.password_mismatch)
        else -> null
    }

    private fun descriptionError(description: String): UiText? =
        if (description.length > productDescriptionMaxLength) {
            UiText.Res(R.string.validation_description_max, listOf(productDescriptionMaxLength))
        } else {
            null
        }

    private fun foodTypeError(foodType: String): UiText? = when {
        foodType.isBlank() -> UiText.Res(R.string.validation_food_type_required)
        foodType.trim().length > productTypeMaxLength -> UiText.Res(
            R.string.validation_food_type_max,
            listOf(productTypeMaxLength),
        )
        else -> null
    }

    private fun positivePriceError(price: Int?): UiText? {
        if (price == null) return UiText.Res(R.string.validation_number_required)
        return if (price < priceMin) UiText.Res(R.string.validation_price_positive) else null
    }

    private fun discountPriceError(discount: Int?, normal: Int?): UiText? {
        positivePriceError(discount)?.let { return it }
        if (normal != null && normal >= priceMin && discount != null && discount >= normal) {
            return UiText.Res(R.string.validation_discount_less_than_normal)
        }
        return null
    }

    private fun stockError(stock: Int?): UiText? {
        if (stock == null) return UiText.Res(R.string.validation_number_required)
        return when {
            stock < stockMin -> UiText.Res(R.string.validation_stock_min, listOf(stockMin))
            stock > stockMax -> UiText.Res(R.string.validation_stock_max, listOf(stockMax))
            else -> null
        }
    }

    private fun expiryError(value: String?): UiText? =
        if (isValidExpiry(value)) null else UiText.Res(R.string.validation_expiry_invalid)

    private fun isValidExpiry(value: String?): Boolean =
        value.isNullOrBlank() || parseExpiry(value.trim()) != null

    private fun parseExpiry(value: String): Date? {
        // Backend menyimpan waktu lokal tanpa zona dan fraksi detik.
        val normalized = value.trim()
            .replace('T', ' ')
            .replace(expiryZoneSuffix, "")
            .replace(expiryFractionSuffix, "")
        for (pattern in expiryInputFormats) {
            val format = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
            try {
                val parsed = format.parse(normalized)
                if (parsed != null && format.format(parsed) == normalized) return parsed
            } catch (_: Exception) {
                // Coba format input berikutnya.
            }
        }
        return null
    }

    private fun storageError(storage: String): UiText? =
        if (storage in storageValues) null else UiText.Res(R.string.validation_storage_invalid)

    private fun imageResult(mimeType: String?, bytes: ByteArray?, maxBytes: Int): ValidationResult {
        if (bytes == null || bytes.isEmpty()) {
            return ValidationResult.of(ValidationField.IMAGE to UiText.Res(R.string.validation_image_required))
        }
        val error = when {
            mimeType == null || mimeType !in imageMimeTypes -> UiText.Res(R.string.validation_image_type)
            bytes.size > maxBytes -> UiText.Res(R.string.validation_image_size, listOf(maxBytes))
            !isDecodableImage(bytes) -> UiText.Res(R.string.validation_image_invalid)
            else -> null
        }
        return ValidationResult.of(ValidationField.IMAGE to error)
    }

    private fun isDecodableImage(bytes: ByteArray): Boolean =
        runCatching {
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching false
            bitmap.recycle()
            true
        }.getOrDefault(false)
}
