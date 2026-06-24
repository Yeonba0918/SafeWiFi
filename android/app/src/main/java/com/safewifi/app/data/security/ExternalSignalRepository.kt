package com.safewifi.app.data.security

import com.safewifi.app.domain.model.RttObservation
import com.safewifi.app.domain.model.WipsAlert

interface ExternalSignalRepository {
    suspend fun getRttObservations(): List<RttObservation>
    suspend fun getWipsAlerts(): List<WipsAlert>
}
