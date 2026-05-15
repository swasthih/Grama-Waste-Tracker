package com.gramawaste.data.repository

import com.google.firebase.database.*
import com.gramawaste.data.model.BlackspotReport
import com.gramawaste.data.model.TractorLocation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseRepository {

    // ✅ Correct regional database URL
    private val db: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(
            "https://gramawastetracker-53290-default-rtdb.asia-southeast1.firebasedatabase.app/"
        )
    }

    // ── Tractor Location ───────────────────────────────────────────────────────

    fun tractorLocationFlow(): Flow<TractorLocation?> = callbackFlow {

        val ref = db.getReference("tractor/location")

        val listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                val loc = snapshot.getValue(TractorLocation::class.java)

                if (loc != null) {
                    trySend(loc)
                } else {
                    // ✅ fallback (Udupi)
                    trySend(
                        TractorLocation(
                            latitude = 13.3409,
                            longitude = 74.7421,
                            driverName = "Demo Driver"
                        )
                    )
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        ref.addValueEventListener(listener)

        awaitClose {
            ref.removeEventListener(listener)
        }
    }

    suspend fun updateTractorLocation(location: TractorLocation) {
        db.getReference("tractor/location")
            .setValue(location)
            .await()
    }

    // ── Blackspot Reports ──────────────────────────────────────────────────────

    suspend fun submitBlackspotReport(report: BlackspotReport): String {

        val ref = db.getReference("blackspots").push()

        val withId = report.copy(
            id = ref.key ?: UUID.randomUUID().toString()
        )

        ref.setValue(withId).await()

        return withId.id
    }

    fun allBlackspotsFlow(): Flow<List<BlackspotReport>> = callbackFlow {

        val ref = db.getReference("blackspots")

        val listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull {
                    it.getValue(BlackspotReport::class.java)
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        ref.addValueEventListener(listener)

        awaitClose {
            ref.removeEventListener(listener)
        }
    }

    suspend fun resolveBlackspot(id: String) {
        db.getReference("blackspots/$id/status")
            .setValue(BlackspotReport.STATUS_RESOLVED)
            .await()
    }

    // ── Schedule (FIXED) ─────────────────────────────────────────────

    fun scheduleFlow(): Flow<String> = callbackFlow {

        val ref = db.getReference("schedule/default")

        val listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val schedule = snapshot.getValue(String::class.java)

                // ✅ Correct fallback
                trySend(schedule ?: "Mon – Fri\n7:00 AM – 9:00 AM")
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        ref.addValueEventListener(listener)

        awaitClose {
            ref.removeEventListener(listener)
        }
    }
}