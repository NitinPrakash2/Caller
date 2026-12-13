package com.smartcallid.app.data.model

enum class VerificationStatus(val label: String, val description: String) {
    VERIFIED(
        label = "VERIFIED",
        description = "Confirmed through a reliable official or user-verified source"
    ),
    POSSIBLE_MATCH(
        label = "POSSIBLE MATCH",
        description = "Unconfirmed association via known virtual/masked prefix pattern"
    ),
    UNKNOWN(
        label = "UNKNOWN",
        description = "No reliable company match found in local database"
    )
}

enum class NumberMatchType {
    EXACT,
    PREFIX
}
