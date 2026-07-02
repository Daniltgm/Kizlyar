package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// --- BEAUTIFUL GRADIENT CANVAS DRAWABLE PLACEHOLDERS ---
@Composable
fun ListingImagePlaceholder(
    photoId: String,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val cleanId = photoId.lowercase().trim()

    val brush = when {
        cleanId.contains("knife") || cleanId.contains("silver") -> Brush.linearGradient(
            colors = listOf(Color(0xFF2C3E50), Color(0xFFBDC3C7))
        )
        cleanId.contains("car") || cleanId.contains("purple") -> Brush.linearGradient(
            colors = listOf(Color(0xFF4A148C), Color(0xFF8E24AA), Color(0xFFE040FB))
        )
        cleanId.contains("home") || cleanId.contains("cozy") -> Brush.linearGradient(
            colors = listOf(Color(0xFFD35400), Color(0xFFF39C12))
        )
        cleanId.contains("carpet") || cleanId.contains("red") -> Brush.linearGradient(
            colors = listOf(Color(0xFF8B0000), Color(0xFFD32F2F), Color(0xFFFF5252))
        )
        cleanId.contains("fish") || cleanId.contains("blue") -> Brush.linearGradient(
            colors = listOf(Color(0xFF0D47A1), Color(0xFF1976D2), Color(0xFF03A9F4))
        )
        cleanId.contains("gold") -> Brush.radialGradient(
            colors = listOf(Color(0xFFFFD54F), Color(0xFF8D6E63), Color(0xFF3E2723))
        )
        cleanId.contains("restaurant") || cleanId.contains("kebab") -> Brush.linearGradient(
            colors = listOf(Color(0xFFBF360C), Color(0xFFF4511E), Color(0xFFFFAB91))
        )
        cleanId.contains("beauty") -> Brush.linearGradient(
            colors = listOf(Color(0xFF880E4F), Color(0xFFC2185B), Color(0xFFF48FB1))
        )
        cleanId.contains("pharmacy") -> Brush.linearGradient(
            colors = listOf(Color(0xFF004D40), Color(0xFF00796B), Color(0xFF80CBC4))
        )
        else -> Brush.linearGradient(
            colors = listOf(Color(0xFF005F73), Color(0xFF0A9396), Color(0xFF94D2BD))
        )
    }

    Box(
        modifier = modifier
            .background(brush)
            .clip(RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            when {
                cleanId.contains("knife") -> {
                    // Draw abstract knife blade & hilt
                    val path = Path().apply {
                        moveTo(width * 0.2f, height * 0.7f)
                        lineTo(width * 0.8f, height * 0.3f)
                        lineTo(width * 0.75f, height * 0.25f)
                        lineTo(width * 0.15f, height * 0.65f)
                        close()
                    }
                    drawPath(path, Color.White.copy(alpha = 0.8f))
                    // Hilt
                    drawRect(
                        color = Color(0xFF3E2723),
                        topLeft = Offset(width * 0.1f, height * 0.68f),
                        size = Size(width * 0.15f, height * 0.12f)
                    )
                }
                cleanId.contains("car") -> {
                    // Draw sleek sports car silhouette
                    val path = Path().apply {
                        moveTo(width * 0.15f, height * 0.65f)
                        lineTo(width * 0.3f, height * 0.65f)
                        lineTo(width * 0.4f, height * 0.48f)
                        lineTo(width * 0.7f, height * 0.48f)
                        lineTo(width * 0.82f, height * 0.60f)
                        lineTo(width * 0.9f, height * 0.65f)
                        lineTo(width * 0.15f, height * 0.65f)
                        close()
                    }
                    drawPath(path, Color.White.copy(alpha = 0.85f))
                    drawCircle(Color.Black, radius = width * 0.08f, center = Offset(width * 0.32f, height * 0.65f))
                    drawCircle(Color.Black, radius = width * 0.08f, center = Offset(width * 0.72f, height * 0.65f))
                }
                cleanId.contains("home") -> {
                    // Draw cozy cottage
                    val roof = Path().apply {
                        moveTo(width * 0.5f, height * 0.25f)
                        lineTo(width * 0.85f, height * 0.55f)
                        lineTo(width * 0.15f, height * 0.55f)
                        close()
                    }
                    drawPath(roof, Color(0xFFC0392B))
                    drawRect(Color.White.copy(alpha = 0.85f), topLeft = Offset(width * 0.25f, height * 0.55f), size = Size(width * 0.5f, height * 0.35f))
                    drawRect(Color(0xFF7E5109), topLeft = Offset(width * 0.45f, height * 0.68f), size = Size(width * 0.12f, height * 0.22f))
                }
                cleanId.contains("carpet") -> {
                    // Draw Caucasus intricate diamond pattern
                    val diamond = Path().apply {
                        moveTo(width * 0.5f, height * 0.2f)
                        lineTo(width * 0.8f, height * 0.5f)
                        lineTo(width * 0.5f, height * 0.8f)
                        lineTo(width * 0.2f, height * 0.5f)
                        close()
                    }
                    drawPath(diamond, Color.White.copy(alpha = 0.25f))
                    drawPath(diamond, Color(0xFFD4AF37), style = Stroke(width = 4f))

                    // Inner cross
                    drawLine(Color(0xFFD4AF37), start = Offset(width * 0.5f, height * 0.3f), end = Offset(width * 0.5f, height * 0.7f), strokeWidth = 5f)
                    drawLine(Color(0xFFD4AF37), start = Offset(width * 0.3f, height * 0.5f), end = Offset(width * 0.7f, height * 0.5f), strokeWidth = 5f)
                }
                cleanId.contains("fish") -> {
                    // Draw fish waves
                    val fish = Path().apply {
                        moveTo(width * 0.25f, height * 0.5f)
                        quadraticTo(width * 0.5f, height * 0.3f, width * 0.7f, height * 0.5f)
                        quadraticTo(width * 0.5f, height * 0.7f, width * 0.25f, height * 0.5f)
                    }
                    drawPath(fish, Color.White.copy(alpha = 0.8f))
                    // Tail
                    val tail = Path().apply {
                        moveTo(width * 0.7f, height * 0.5f)
                        lineTo(width * 0.82f, height * 0.4f)
                        lineTo(width * 0.82f, height * 0.6f)
                        close()
                    }
                    drawPath(tail, Color.White.copy(alpha = 0.8f))
                }
                else -> {
                    // Abstract grid patterns
                    drawCircle(Color.White.copy(alpha = 0.2f), radius = width * 0.25f, center = Offset(width * 0.5f, height * 0.5f))
                }
            }
        }

        if (showLabel) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = when {
                        cleanId.contains("knife") -> "PP Kizlyar Steel"
                        cleanId.contains("car") -> "Lada Priora"
                        cleanId.contains("home") -> "Moskovskaya Apt"
                        cleanId.contains("carpet") -> "Tabasaran Wool"
                        cleanId.contains("fish") -> "Terek River Som"
                        cleanId.contains("silver") -> "Kubachi Silver"
                        else -> "Local Photo"
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// --- RUSSIAN PHONE NUMBER FORMATTER & MASK ---
class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        // Formats input digits to: +7 (XXX) XXX-XX-XX
        val clean = text.text.filter { it.isDigit() }
        val out = StringBuilder()

        out.append("+7 ")
        if (clean.isNotEmpty()) {
            out.append("(")
            val mask1 = clean.take(3)
            out.append(mask1)
            if (mask1.length < 3) return buildTransformedText(text, out, clean)
            out.append(") ")
        }
        if (clean.length > 3) {
            val mask2 = clean.drop(3).take(3)
            out.append(mask2)
            if (clean.length < 6) return buildTransformedText(text, out, clean)
            out.append("-")
        }
        if (clean.length > 6) {
            val mask3 = clean.drop(6).take(2)
            out.append(mask3)
            if (clean.length < 8) return buildTransformedText(text, out, clean)
            out.append("-")
        }
        if (clean.length > 8) {
            val mask4 = clean.drop(8).take(2)
            out.append(mask4)
        }

        return buildTransformedText(text, out, clean)
    }

    private fun buildTransformedText(original: AnnotatedString, out: StringBuilder, clean: String): TransformedText {
        val phoneOffsetMapper = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val digitsBefore = original.text.take(offset).filter { it.isDigit() }.length
                return when {
                    digitsBefore <= 0 -> 3
                    digitsBefore <= 3 -> digitsBefore + 4 // "+7 (X..."
                    digitsBefore <= 6 -> digitsBefore + 6 // "+7 (XXX) X..."
                    digitsBefore <= 8 -> digitsBefore + 7 // "+7 (XXX) XXX-X..."
                    else -> digitsBefore + 8              // "+7 (XXX) XXX-XX-X..."
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val digitsInTransformed = out.take(offset).filter { it.isDigit() }.length
                // compensate for the "+7" prefix which corresponds to no digits in the empty original
                val result = if (digitsInTransformed <= 1) 0 else digitsInTransformed - 1
                return result.coerceAtMost(original.length)
            }
        }
        return TransformedText(AnnotatedString(out.toString()), phoneOffsetMapper)
    }
}

@Composable
fun KizlyarPhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Phone Number",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            // Keep only digits
            val filtered = input.filter { it.isDigit() }
            if (filtered.length <= 10) {
                onValueChange(filtered)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        visualTransformation = PhoneVisualTransformation(),
        placeholder = { Text("928 123-45-67") },
        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone Icon", tint = MaterialTheme.colorScheme.primary) },
        isError = isError,
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        supportingText = {
            if (isError && errorMessage != null) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }
        }
    )
}

// --- ADDRESS AUTOCOMPLETE AUTO-FILL FIELD ---
private val KIZLYAR_STREETS = listOf(
    "Moskovskaya St", "Lenina St", "Gorkogo St", "Pobedy St", "Ordzhonikidze St",
    "Groznenskaya St", "Kominterna St", "Sovietskaya St", "Krasnoarmeyskaya St", "Kutuzova St",
    "Kizlyarskaya St", "Shamil St", "Dagestanskaya St", "Kirov St", "Nekrasova St"
)

@Composable
fun KizlyarAddressAutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Location / Address in Kizlyar"
) {
    var expanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val filteredStreets = remember(value) {
        if (value.length < 2) emptyList()
        else KIZLYAR_STREETS.filter { it.lowercase().contains(value.lowercase()) && it != value }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true
            },
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange(""); expanded = false }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            placeholder = { Text("e.g. Moskovskaya St 45") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (filteredStreets.isNotEmpty() && expanded) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 64.dp)
                    .shadow(8.dp)
                    .align(Alignment.TopStart),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    filteredStreets.forEach { street ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onValueChange(street)
                                    expanded = false
                                    focusManager.clearFocus()
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = "History", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(street, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- RATING BAR FOR DIRECTORY ---
@Composable
fun KizlyarRatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: Int = 16
) {
    Row(modifier = modifier) {
        val filledStars = rating.toInt()
        val halfStar = (rating - filledStars) >= 0.5f
        for (i in 1..5) {
            when {
                i <= filledStars -> Icon(
                    Icons.Default.Star,
                    contentDescription = "Star",
                    tint = Color(0xFFF1C40F),
                    modifier = Modifier.size(starSize.dp)
                )
                i == filledStars + 1 && halfStar -> Icon(
                    Icons.Default.StarHalf,
                    contentDescription = "Half Star",
                    tint = Color(0xFFF1C40F),
                    modifier = Modifier.size(starSize.dp)
                )
                else -> Icon(
                    Icons.Default.StarBorder,
                    contentDescription = "Empty Star",
                    tint = Color.Gray.copy(alpha = 0.5f),
                    modifier = Modifier.size(starSize.dp)
                )
            }
        }
    }
}

// --- REUSABLE M3 HEADER / BANNER ---
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(actionText, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
