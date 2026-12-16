package top.zoroli.ditv.tv.sync.repositories

import top.zoroli.ditv.tv.sync.CloudSyncData

interface CloudSyncRepository {
    suspend fun push(data: CloudSyncData): Boolean
    suspend fun pull(): CloudSyncData
}