package com.example.data.local

import kotlinx.coroutines.flow.Flow

class KaryaRepository(private val dao: KaryaDao) {
    val allConversations: Flow<List<ConversationEntity>> = dao.getAllConversations()
    val allArtifacts: Flow<List<ArtifactEntity>> = dao.getAllArtifacts()

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        dao.getMessagesForConversation(conversationId)

    suspend fun getMessagesSnapshot(conversationId: Long): List<MessageEntity> =
        dao.getMessagesSnapshot(conversationId)

    suspend fun createConversation(title: String): Long {
        val now = System.currentTimeMillis()
        return dao.insertConversation(
            ConversationEntity(
                title = title,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateConversationTitle(conversationId: Long, title: String) {
        dao.updateConversationMeta(conversationId, title, System.currentTimeMillis())
    }

    suspend fun deleteConversation(conversationId: Long) {
        dao.deleteConversationById(conversationId)
    }

    suspend fun addMessage(
        conversationId: Long,
        role: String,
        content: String,
        modelUsed: String = ""
    ): Long {
        val now = System.currentTimeMillis()
        dao.touchConversation(conversationId, now)
        return dao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = role,
                content = content,
                modelUsed = modelUsed,
                createdAt = now
            )
        )
    }

    suspend fun saveArtifact(
        conversationId: Long,
        messageId: Long,
        title: String,
        type: String,
        htmlCode: String
    ): Long {
        return dao.insertArtifact(
            ArtifactEntity(
                conversationId = conversationId,
                messageId = messageId,
                title = title,
                type = type,
                htmlCode = htmlCode,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteArtifact(artifactId: Long) {
        dao.deleteArtifactById(artifactId)
    }
}
