package dev.meloda.shelt.common

import dev.meloda.shelt.common.Field.Missing.asField
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.Event
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UpdateUserEntity
import dev.meloda.shelt.model.entity.UserEntity
import dev.meloda.shelt.repository.NodeRepository
import dev.meloda.shelt.repository.UserRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import java.util.*
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class UserStatusManager(
    private val userRepository: UserRepository,
    private val nodeRepository: NodeRepository,
    private val nodeDeployManager: NodeDeployManager,
    private val eventManager: EventManager,
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            logger.errorTag(TAG, throwable.stackTraceToString())
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    fun init() {
        if (!Environment.enableUserStatusManager) {
            logger.debugTag(TAG, "USER STATUS MANAGER WAS NOT ENABLED")
            return
        }

        logger.debugTag(TAG, "STARTED")

        val executor = Executors.newSingleThreadScheduledExecutor()

        executor.scheduleAtFixedRate(
            { launch { syncUserStatus() } },
            0,
            TimeUnit.MINUTES.toMillis(1),
            TimeUnit.MILLISECONDS
        )
    }

    fun syncUserStatusAsync() {
        launch { syncUserStatus() }
    }

    suspend fun syncUserStatus() {
        logger.debugTag(TAG, "JOB STARTED")

        val userIdsToExpire = mutableListOf<UUID>()
        val userIdsToExhaust = mutableListOf<UUID>()

        val now = Clock.System.now()

        logger.debugTag(TAG, "now=$now")

        val usersActiveExpirableExhaustable = userRepository.getAllActiveExpirableExhaustable()

        logger.debugTag(
            TAG,
            "ACTIVE EXPIRABLE USERS IDS = [${usersActiveExpirableExhaustable.map(UserEntity::id).joinToString()}]"
        )

        usersActiveExpirableExhaustable.forEach { user ->
            when {
                user.expiredAt != null && user.expiredAt < now -> {
                    userIdsToExpire += user.id
                }

                user.totalTraffic != null && user.totalTraffic < (user.download + user.upload) -> {
                    userIdsToExhaust += user.id
                }
            }
        }

        if (userIdsToExpire.isNotEmpty()) {
            logger.debugTag(TAG, "USER IDS TO EXPIRE = [${userIdsToExpire.joinToString()}]")

            userRepository.updateAll(userIdsToExpire, UpdateUserEntity(status = UserStatus.EXPIRED.asField()))

            val userNodeIds = nodeRepository.getByUserIds(userIdsToExpire).map(NodeEntity::id)

            logger.debugTag(TAG, "THESE NODES WILL BE RE-DEPLOYED: [${userNodeIds.joinToString()}]")
            nodeDeployManager.deployNodesAsync(userNodeIds)

            eventManager.handleEvent(Event.Expiration(userIds = userIdsToExpire, message = null))
        } else {
            logger.debugTag(TAG, "NO TO BE EXPIRED USERS FOUND")
        }

        if (userIdsToExhaust.isNotEmpty()) {
            logger.debugTag(TAG, "USER IDS TO EXHAUST = [${userIdsToExhaust.joinToString()}]")

            userRepository.updateAll(userIdsToExhaust, UpdateUserEntity(status = UserStatus.EXHAUSTED.asField()))

            val userNodeIds = nodeRepository.getByUserIds(userIdsToExhaust).map(NodeEntity::id)

            logger.debugTag(TAG, "THESE NODES WILL BE RE-DEPLOYED: [${userNodeIds.joinToString()}]")
            nodeDeployManager.deployNodesAsync(userNodeIds)

            eventManager.handleEvent(Event.Exhaustion(userIds = userIdsToExhaust))
        } else {
            logger.debugTag(TAG, "NO TO BE EXHAUSTED USERS FOUND")
        }

        val usersIllegallyNotActive = userRepository.getAllIllegallyNotActive()
        val usersIllegallyNotActiveIds = usersIllegallyNotActive.map(UserEntity::id)
        if (usersIllegallyNotActiveIds.isNotEmpty()) {
            logger.debugTag(TAG, "USER IDS TO ACTIVATE = [${usersIllegallyNotActiveIds.joinToString()}]")

            userRepository.updateAll(usersIllegallyNotActiveIds, UpdateUserEntity(status = UserStatus.ACTIVE.asField()))

            val userNodeIds = nodeRepository.getByUserIds(usersIllegallyNotActiveIds).map(NodeEntity::id)

            logger.debugTag(TAG, "THESE NODES WILL BE RE-DEPLOYED: [${userNodeIds.joinToString()}]")
            nodeDeployManager.deployNodesAsync(userNodeIds)
        } else {
            logger.debugTag(TAG, "NO TO BE ACTIVATED USERS FOUND")
        }
    }

    companion object {
        private const val TAG = "USER STATUS MANAGER"
    }
}
