package com.happypuppy.mathx_ray.ui.screens

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.about_back
import com.happypuppy.mathx_ray.resources.about_copyright
import com.happypuppy.mathx_ray.resources.about_families_note
import com.happypuppy.mathx_ray.resources.about_licenses_close
import com.happypuppy.mathx_ray.resources.about_privacy_policy
import com.happypuppy.mathx_ray.resources.about_rate_app
import com.happypuppy.mathx_ray.resources.about_rate_app_ios
import com.happypuppy.mathx_ray.resources.about_title
import com.happypuppy.mathx_ray.resources.about_trust_badge
import com.happypuppy.mathx_ray.resources.app_title
import com.happypuppy.mathx_ray.resources.parent_gate_app_store_unavailable
import com.happypuppy.mathx_ray.resources.parent_gate_browser_unavailable
import com.happypuppy.mathx_ray.resources.parent_gate_store_unavailable
import com.happypuppy.mathx_ray.resources.settings_about_licenses_body
import com.happypuppy.mathx_ray.resources.settings_about_licenses_body_ios
import com.happypuppy.mathx_ray.resources.settings_about_licenses_title
import com.happypuppy.mathx_ray.resources.settings_about_privacy_body
import com.happypuppy.mathx_ray.resources.settings_about_privacy_body_ios
import com.happypuppy.mathx_ray.resources.settings_about_tagline
import com.happypuppy.mathx_ray.resources.settings_about_version
import com.happypuppy.mathx_ray.resources.settings_studio_brand
import com.happypuppy.mathx_ray.resources.happy_puppy_logo_badge

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.platform.PlatformConfig
import com.happypuppy.mathx_ray.platform.rememberAppVersionInfo
import com.happypuppy.mathx_ray.platform.rememberPlatformExternalLinkHandler
import com.happypuppy.mathx_ray.ui.components.BuddyBadge
import com.happypuppy.mathx_ray.ui.components.BuddyMood
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.darkModeCardBorder
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPrivacyPolicy: (() -> Unit)? = null,
    onOpenRateApp: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val externalLinkHandler = rememberPlatformExternalLinkHandler()
    var pendingGate by rememberSaveable { mutableStateOf<ParentGateDestination?>(null) }
    var showLicensesDialog by rememberSaveable { mutableStateOf(false) }

    val versionText = rememberAppVersionInfo()
    val browserErrorMsg = stringResource(Res.string.parent_gate_browser_unavailable, PRIVACY_POLICY_URL)
    val storeErrorMsg = stringResource(
        if (PlatformConfig.isIos) Res.string.parent_gate_app_store_unavailable
        else Res.string.parent_gate_store_unavailable,
    )

    fun runGatedAction(destination: ParentGateDestination) {
        when (destination) {
            ParentGateDestination.PrivacyPolicy -> {
                if (onOpenPrivacyPolicy != null) {
                    onOpenPrivacyPolicy()
                } else {
                    externalLinkHandler.openUrl(PRIVACY_POLICY_URL) {
                        scope.launch { snackbarHostState.showSnackbar(browserErrorMsg) }
                    }
                }
            }
            ParentGateDestination.PlayStore -> {
                if (onOpenRateApp != null) {
                    onOpenRateApp()
                } else {
                    externalLinkHandler.openStoreReview {
                        scope.launch { snackbarHostState.showSnackbar(storeErrorMsg) }
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.about_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.about_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                BuddyBadge(mood = BuddyMood.Proud, size = 64.dp)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(Res.string.app_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = stringResource(Res.string.settings_about_version, versionText),
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(Res.string.settings_about_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(Res.string.about_trust_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(Res.string.about_families_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    border = darkModeCardBorder(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AboutLinkRow(
                            title = stringResource(Res.string.about_privacy_policy),
                            icon = Icons.Outlined.Policy,
                            isExternalLink = true,
                            onClick = { pendingGate = ParentGateDestination.PrivacyPolicy },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        if (PlatformConfig.supportsStoreReview || onOpenRateApp != null) {
                            AboutLinkRow(
                                title = stringResource(
                                    if (PlatformConfig.isIos) Res.string.about_rate_app_ios
                                    else Res.string.about_rate_app,
                                ),
                                icon = Icons.Outlined.StarOutline,
                                isExternalLink = false,
                                onClick = { pendingGate = ParentGateDestination.PlayStore },
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                        AboutLinkRow(
                            title = stringResource(Res.string.settings_about_licenses_title),
                            icon = Icons.Outlined.Code,
                            isExternalLink = false,
                            onClick = { showLicensesDialog = true },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Image(
                    painter = painterResource(Res.drawable.happy_puppy_logo_badge),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.settings_studio_brand),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.about_copyright),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    val gated = pendingGate
    if (gated != null) {
        ParentGateDialog(
            destination = gated,
            onPassed = {
                pendingGate = null
                runGatedAction(gated)
            },
            onDismiss = { pendingGate = null },
        )
    }

    if (showLicensesDialog) {
        val parentDensity = LocalDensity.current
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                CompositionLocalProvider(LocalDensity provides parentDensity) {
                    Text(
                        text = stringResource(Res.string.settings_about_licenses_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            },
            text = {
                CompositionLocalProvider(LocalDensity provides parentDensity) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (PlatformConfig.isIos) Res.string.settings_about_licenses_body_ios
                                else Res.string.settings_about_licenses_body,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                if (PlatformConfig.isIos) Res.string.settings_about_privacy_body_ios
                                else Res.string.settings_about_privacy_body,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                CompositionLocalProvider(LocalDensity provides parentDensity) {
                    TextButton(onClick = { showLicensesDialog = false }) {
                        Text(stringResource(Res.string.about_licenses_close))
                    }
                }
            },
        )
    }
}

@Composable
private fun AboutLinkRow(
    title: String,
    icon: ImageVector,
    isExternalLink: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = if (isExternalLink) {
                Icons.AutoMirrored.Filled.OpenInNew
            } else {
                Icons.AutoMirrored.Filled.KeyboardArrowRight
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview
@Composable
private fun AboutScreenPreview() {
    MathXRayTheme(dynamicColor = false) {
        AboutScreen(onNavigateBack = {})
    }
}
