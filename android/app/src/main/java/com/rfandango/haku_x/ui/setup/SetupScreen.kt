package com.rfandango.haku_x.ui.setup

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.rfandango.haku_x.R
import com.rfandango.haku_x.data.AppPrefs
import com.rfandango.haku_x.data.Storage
import com.rfandango.haku_x.romm.RomMLibrary
import com.rfandango.haku_x.ui.common.OnboardingCard
import com.rfandango.haku_x.ui.common.OnboardingLead
import com.rfandango.haku_x.ui.common.OnboardingPage
import io.github.theprismsystem.romm.ui.RomMSettingsActivity

/**
 * First run: the games folder, the one thing the native core needs (it boots
 * titles with its own kernel and keeps the hard disk in app storage, so no
 * BIOS, flash or disk image is asked for).
 */
@Composable
fun SetupScreen(onDone: () -> Unit) {
  val context = LocalContext.current
  val prefs = remember { AppPrefs(context) }
  var folder by remember { mutableStateOf(prefs.gamesFolderUri) }
  var signedIn by remember { mutableStateOf(RomMLibrary.isSignedIn) }
  LifecycleResumeEffect(Unit) {
    signedIn = RomMLibrary.isSignedIn
    onPauseOrDispose {}
  }
  val ready = remember(folder, signedIn) { signedIn || Storage.isFolderReady(context, folder) }

  val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
    if (uri != null) {
      Storage.persistPermission(context, uri)
      prefs.gamesFolderUri = uri
      folder = uri
    }
  }

  OnboardingPage(stringResource(R.string.setup_title)) {
    OnboardingLead(stringResource(R.string.setup_subtitle))
    OnboardingCard(stringResource(R.string.setup_disc_title)) {
      Text(
        stringResource(R.string.setup_disc_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        stringResource(
          R.string.setup_disc_value,
          folder?.let { Storage.folderLabel(context, it) } ?: stringResource(R.string.setup_not_set),
        ),
        style = MaterialTheme.typography.bodyMedium,
      )
      OutlinedButton(onClick = { pickFolder.launch(folder) }) {
        Text(stringResource(R.string.setup_pick_disc))
      }
    }
    OnboardingCard(stringResource(R.string.settings_romm)) {
      Text(
        stringResource(if (signedIn) R.string.setup_romm_signed_in else R.string.setup_romm_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(onClick = { context.startActivity(Intent(context, RomMSettingsActivity::class.java)) }) {
        Text(stringResource(R.string.setup_romm_open))
      }
    }
    Spacer(Modifier.height(8.dp))
    Button(
      onClick = {
        prefs.setupComplete = true
        onDone()
      },
      enabled = ready,
      modifier = Modifier.align(Alignment.End),
    ) {
      Text(stringResource(R.string.setup_finish))
    }
  }
}
