package com.wdevs.agendly.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agendly.app.ui.theme.AgendlyColors
import java.io.File

@Composable
fun rememberImagenDesdeUri(uriString: String?): ImageBitmap? {
    val context = LocalContext.current
    return remember(uriString) {
        if (uriString.isNullOrBlank()) return@remember null
        try {
            val archivoLocal = File(uriString)
            if (archivoLocal.exists()) {
                BitmapFactory.decodeFile(archivoLocal.absolutePath)?.asImageBitmap()
            } else {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun LogoAgendlyImagen(
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resId = remember(context) {
        val pngId = context.resources.getIdentifier("agendly_logo", "drawable", context.packageName)
        if (pngId != 0) pngId
        else context.resources.getIdentifier("agendly_logoo", "drawable", context.packageName)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AgendlyColors.BgCard,
        border = BorderStroke(1.5.dp, AgendlyColors.TealAccent),
        modifier = modifier.size(size)
    ) {
        if (resId != 0) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Agendly",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Agendly",
                    tint = AgendlyColors.TealAccent,
                    modifier = Modifier.size(size * 0.55f)
                )
            }
        }
    }
}

@Composable
fun AvatarPerfilEditable(
    fotoUri: String?,
    onSeleccionarFoto: (String) -> Unit,
    size: Dp = 76.dp,
    editable: Boolean = true,
    modifier: Modifier = Modifier
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSeleccionarFoto(uri.toString())
        }
    }
    val bitmap = rememberImagenDesdeUri(fotoUri)

    Surface(
        shape = CircleShape,
        color = AgendlyColors.BgInput,
        border = BorderStroke(2.dp, AgendlyColors.TealAccent),
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (editable) {
                    Modifier.clickable {
                        launcher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Perfil",
                    tint = AgendlyColors.TealAccent,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

@Composable
fun ImagenNegocioPrincipal(
    imagenUri: String?,
    height: Dp = 140.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberImagenDesdeUri(imagenUri)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AgendlyColors.BgInput,
        border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Imagen del negocio",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = "Negocio",
                    tint = AgendlyColors.TealAccent,
                    modifier = Modifier.size(42.dp)
                )
            }
        }
    }
}