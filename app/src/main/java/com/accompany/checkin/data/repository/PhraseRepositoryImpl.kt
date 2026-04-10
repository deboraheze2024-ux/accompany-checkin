package com.accompany.checkin.data.repository

import com.accompany.checkin.data.local.dao.PhraseDao
import com.accompany.checkin.data.local.entity.PhraseEntity
import com.accompany.checkin.domain.model.Phrase
import com.accompany.checkin.domain.model.PhraseCategory
import com.accompany.checkin.domain.repository.PhraseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhraseRepositoryImpl @Inject constructor(
    private val phraseDao: PhraseDao
) : PhraseRepository {

    override fun getAllPhrases(): Flow<List<Phrase>> {
        return phraseDao.getAllPhrases().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getPhrasesByCategory(category: PhraseCategory): Flow<List<Phrase>> {
        return phraseDao.getPhrasesByCategory(category.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchPhrases(keyword: String): Flow<List<Phrase>> {
        return phraseDao.searchPhrases(keyword).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllCategories(): Flow<List<PhraseCategory>> {
        return phraseDao.getAllCategories().map { categories ->
            categories.map { PhraseCategory.fromString(it) }
        }
    }

    override suspend fun initializeDefaultPhrases() {
        val defaultPhrases = listOf(
            // 鼓励类话术
            PhraseEntity(
                content = "我看到你把所有蜡笔都放回了盒子，这让桌子整洁多了。",
                category = "ENCOURAGE",
                source = "描述式鼓励",
                sortOrder = 1
            ),
            PhraseEntity(
                content = "我注意到你这几天都在练习系鞋带，今天比昨天熟练了。",
                category = "ENCOURAGE",
                source = "描述式鼓励",
                sortOrder = 2
            ),
            PhraseEntity(
                content = "谢谢你帮我摆好碗筷，这真是帮了我一个大忙。",
                category = "ENCOURAGE",
                source = "感激式鼓励",
                sortOrder = 3
            ),
            // 情绪冲突处理
            PhraseEntity(
                content = "你看起来非常生气/难过，我们先各自冷静一下。",
                category = "EMOTION",
                source = "情绪冲突四步法 - 连接情感",
                sortOrder = 1
            ),
            PhraseEntity(
                content = "我看得出来，让你做作业让你很烦躁。",
                category = "EMOTION",
                source = "情绪冲突四步法 - 表达理解",
                sortOrder = 2
            ),
            PhraseEntity(
                content = "我有时候遇到不想做又必须做的事，也会觉得很烦。",
                category = "EMOTION",
                source = "情绪冲突四步法 - 表达同情",
                sortOrder = 3
            ),
            PhraseEntity(
                content = "那我们一起想想，怎样才能让做作业时间不那么难受？你有什么主意？",
                category = "EMOTION",
                source = "情绪冲突四步法 - 共同解决",
                sortOrder = 4
            ),
            // 大人犯错矫正
            PhraseEntity(
                content = "我向你道歉，我刚才对你大吼大叫，这是不对的。",
                category = "ADULT_MISTAKE",
                source = "矫正错误的三个R - 承认",
                sortOrder = 1
            ),
            PhraseEntity(
                content = "这一定让你很难过，对不起。",
                category = "ADULT_MISTAKE",
                source = "矫正错误的三个R - 和好",
                sortOrder = 2
            ),
            PhraseEntity(
                content = "下次我感到要生气时，我们一起想想我可以怎么做更好？",
                category = "ADULT_MISTAKE",
                source = "矫正错误的三个R - 解决",
                sortOrder = 3
            ),
            // 孩子犯错
            PhraseEntity(
                content = "发生了什么事情？（不带评判）",
                category = "CHILD_MISTAKE",
                source = "启发式提问",
                sortOrder = 1
            ),
            PhraseEntity(
                content = "你这样做是因为...（猜测孩子的感受和动机）",
                category = "CHILD_MISTAKE",
                source = "启发式提问",
                sortOrder = 2
            ),
            PhraseEntity(
                content = "你觉得我们可以怎么解决这个问题？",
                category = "CHILD_MISTAKE",
                source = "启发式提问",
                sortOrder = 3
            )
        )
        phraseDao.insertPhrases(defaultPhrases)
    }

    private fun PhraseEntity.toDomain(): Phrase {
        return Phrase(
            id = id,
            title = title,
            content = content,
            example = example,
            category = PhraseCategory.fromString(category),
            source = source,
            isActive = isActive
        )
    }
}
