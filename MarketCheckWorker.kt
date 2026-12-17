package ru.brmarketsniper

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Background scheduling scaffold.
 * A compliant public/authorized market-data provider must be integrated here
 * before this worker can perform real listing checks.
 */
class MarketCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Intentionally does not inspect the game client, automate taps,
        // access private endpoints, or make purchases.
        // TODO: query an officially permitted data source and compare listings
        // with the user's locally stored watchlist.
        return Result.success()
    }
}
