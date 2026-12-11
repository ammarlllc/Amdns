package com.lunaparty.shared.ui.components

import android.accounts.AccountManager
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState

@Composable
fun rememberGoogleAccountPickerLauncher(
    onAccountPicked: (String) -> Unit,
    onPickerUnavailableOrCancelled: (String?) -> Unit
): () -> Unit {
    val pickedCallback = rememberUpdatedState(onAccountPicked)
    val cancelCallback = rememberUpdatedState(onPickerUnavailableOrCancelled)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME).orEmpty()
            if (email.isNotBlank()) {
                pickedCallback.value(email)
            } else {
                cancelCallback.value("No Google account was returned. Please try again or use Email below.")
            }
        } else {
            cancelCallback.value(null)
        }
    }

    return {
        runCatching {
            val intent = AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                "Choose a Google Account",
                null,
                null,
                null
            )
            launcher.launch(intent)
        }.onFailure {
            cancelCallback.value("Google Account picker unavailable on this device. Please sign in with Email below.")
        }
    }
}
