package dev.zduvall.flights.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import dev.zduvall.flights.BuildConfig
import dev.zduvall.flights.data.AeroDataBoxClient
import dev.zduvall.flights.data.SettingsRepository
import dev.zduvall.flights.model.UsageLimits
import dev.zduvall.flights.ui.components.StatusMessage
import dev.zduvall.flights.ui.navigation.FlightsTab
import dev.zduvall.flights.ui.navigation.TabScaffold
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.lightClickable
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextField
import com.thelightphone.sdk.ui.LightTextFieldUnderlineStyle
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.gridUnitsAsDp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class SettingsScreen(
    sealedActivity: SealedLightActivity
) : LightScreen<Unit, SettingsScreenViewModel>(sealedActivity) {

    override val viewModelClass: Class<SettingsScreenViewModel>
        get() = SettingsScreenViewModel::class.java

    override fun createViewModel(): SettingsScreenViewModel {
        val settingsRepository = SettingsRepository(lightContext.dataStore)
        val apiClient = AeroDataBoxClient(settingsRepository = settingsRepository)

        return SettingsScreenViewModel(settingsRepository, apiClient)
    }

    @Composable
    override fun Content() {
        val apiKeyValue by viewModel.apiKey.collectAsState()
        val currentLimits by viewModel.usageLimits.collectAsState()

        TabScaffold(
            title = "Settings",
            activeTab = FlightsTab.Settings,
            onNavigate = { navigateTo(it) },
        ) {

            GetApiKey()

            SetApiKey(
                apiKeyValue = apiKeyValue,
                onEditApiKey = {
                    editText(
                        title = "AeroDataBox RapidAPI Key",
                        text = apiKeyValue,
                        autoCapitalize = false,
                    ) { result ->
                        if (result is LightTextEditResult.Submitted) {
                            viewModel.setApiKey(result.text)
                        }
                    }
                },
            )

            if (apiKeyValue.isNotEmpty()) {
                ApiKeyStatus(
                    isLoading = viewModel.isLoading,
                    errorMessage = viewModel.errorMessage,
                    usageLimits = currentLimits,
                    onCheckKey = viewModel::fetchAndSetUsageLimits,
                )
            }

            AppInfo()
        }
    }
}

// =============== Sections ===============

var SECTION_TITLE_VARIANT = LightTextVariant.Copy
var SECTION_TITLE_PADDING_TOP = 1.5f
var SECTION_TITLE_PADDING_BOTTOM = 0.5f
var SECTION_CONTENTS_PADDING_START = 0.75f

// =============== Get API Key Section ===============

/** Displays instructions for getting an API key. */
@Composable
private fun GetApiKey() {
    var isExpanded by remember { mutableStateOf(false) }

    LightText(
        text = "Get API Key",
        variant = SECTION_TITLE_VARIANT,
        modifier = Modifier
            .padding(
                // top -- no top since it's the first section
                bottom = SECTION_TITLE_PADDING_BOTTOM.gridUnitsAsDp(),
            )
            .lightClickable(
                onClick = { isExpanded = !isExpanded }
            )
    )

    if (isExpanded) {
        LightText(
            text = """
                    - Visit https://rapidapi.com/ and create an account
                    - Search the API database for “AeroDataBox” and subscribe to it
                    - Under AeroDataBox go to Authorization tab to find your X-RapidAPI-Key
                    - Enter your API key below to begin using the tool

                    As of December 2026, a free tier is available offering up to 1,600 requests and 400 API units monthly, which should be sufficient for regular personal use. For the latest rate limits and pricing, visit:\n
                    https://rapidapi.com/aedbx-aedbx/api/aerodatabox/pricing.
                """.trimIndent(),
            variant = LightTextVariant.Superfine,
            modifier = Modifier.padding(
                start = SECTION_CONTENTS_PADDING_START.gridUnitsAsDp(),
                end = 0.75f.gridUnitsAsDp(),
            ),
            align = TextAlign.Justify,
            lighten = true,
        )
    }
}

// =============== Set API Key Section ===============

@Composable
private fun SetApiKey(
    apiKeyValue: String,
    onEditApiKey: () -> Unit,
) {
    var isExpanded by remember { mutableStateOf(false) }

    LightText(
        text = "Set API Key",
        variant = SECTION_TITLE_VARIANT,
        modifier = Modifier
            .padding(
                top = SECTION_TITLE_PADDING_TOP.gridUnitsAsDp(),
                bottom = SECTION_TITLE_PADDING_BOTTOM.gridUnitsAsDp(),
            )
            .lightClickable(
                onClick = { isExpanded = !isExpanded }
            )
    )

    if (isExpanded) {
        LightText(
            text = "Provide your AeroDataBox RapidAPI key to start searching for flights.",
            variant = LightTextVariant.Superfine,
            modifier = Modifier.padding(
                start = SECTION_CONTENTS_PADDING_START.gridUnitsAsDp(),
            ),
            lighten = true,
        )

        LightTextField(
            label = "API Key:",
            value = apiKeyValue,
            placeholder = "",
            onClick = onEditApiKey,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = SECTION_CONTENTS_PADDING_START.gridUnitsAsDp(),
                ),
            underlineStyleOverrides = LightTextFieldUnderlineStyle(
                widthFraction = 1.0f,
            )
        )
    }
}

// =============== API Key Status Section ===============

/**
 * Displays the "Check API Key" button and a status line showing
 * loading state, error messages, or fetched usage limits.
 */
@Composable
private fun ApiKeyStatus(
    isLoading: Boolean,
    errorMessage: String?,
    usageLimits: UsageLimits?,
    onCheckKey: () -> Unit,
) {
    // Button to check API key and fetch usage limits
    LightText(
        text = "Check API Key",
        variant = SECTION_TITLE_VARIANT,
        modifier = Modifier
            .padding(
                top = SECTION_TITLE_PADDING_TOP.gridUnitsAsDp(),
                bottom = SECTION_TITLE_PADDING_BOTTOM.gridUnitsAsDp(),
            )
            .lightClickable(
                onClick = onCheckKey,
                enabled = !isLoading
            ),
        lighten = isLoading,
    )

    // Determine status text from loading/error/usage limits
    val statusMessage = when {
        isLoading -> "Loading..."
        errorMessage != null -> errorMessage
        usageLimits != null -> {
            val requestsResetDate = dateFromNowPlusSeconds(usageLimits.requestsReset)
            val unitsResetDate = dateFromNowPlusSeconds(usageLimits.unitsReset)
            "Requests Remaining: ${usageLimits.requestsRemaining}\n" +
                    "Requests Reset: $requestsResetDate\n" +
                    "Units Remaining: ${usageLimits.unitsRemaining}\n" +
                    "Units Reset: $unitsResetDate"
        }

        else -> null
    }

    statusMessage?.let { text -> StatusMessage(text) }
}

/** Returns [LocalDate] that is [seconds] from now (formatted as yyyy-mm-dd) */
private fun dateFromNowPlusSeconds(seconds: Long): LocalDate {
    val zone = ZoneId.systemDefault()
    return Instant.now().plusSeconds(seconds).atZone(zone).toLocalDate()
}

// =============== App Info Section ===============

/** Displays "App Info" section with app info. */
@Composable
private fun AppInfo() {
    var isExpanded by remember { mutableStateOf(false) }

    LightText(
        text = "App Info",
        variant = SECTION_TITLE_VARIANT,
        modifier = Modifier
            .padding(
                top = SECTION_TITLE_PADDING_TOP.gridUnitsAsDp(),
                bottom = SECTION_TITLE_PADDING_BOTTOM.gridUnitsAsDp(),
            )
            .lightClickable(
                onClick = { isExpanded = !isExpanded }
            )
    )

    if (isExpanded) {
        StatusMessage(
            "Version: ${BuildConfig.VERSION_NAME}" +
                    "\n" +
                    "Created by: Zach Duvall" +
                    "\n" +
                    "Github: https://github.com/zduvall/flights"
        )
    }
}