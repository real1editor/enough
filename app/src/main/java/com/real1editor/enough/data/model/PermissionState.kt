package com.real1editor.enough.data.model

data class PermissionState(
    val usageAccess: Boolean = false,
    val overlay: Boolean = false,
    val notifications: Boolean = false,
) {
    val allGranted: Boolean
        get() = usageAccess && overlay && notifications
}
