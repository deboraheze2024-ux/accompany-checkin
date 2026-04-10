package com.accompany.checkin.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.accompany.checkin.data.local.AppDatabase
import com.accompany.checkin.data.local.dao.*
import com.accompany.checkin.data.local.entity.PhraseEntity
import com.accompany.checkin.data.local.entity.TaskEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        taskDaoProvider: Provider<TaskDao>,
        phraseDaoProvider: Provider<PhraseDao>
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "accompany_checkin.db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(
                            taskDaoProvider.get(),
                            phraseDaoProvider.get()
                        )
                    }
                }
            })
            .build()
    }

    private suspend fun populateDatabase(taskDao: TaskDao, phraseDao: PhraseDao) {
        // Initialize default tasks
        val defaultTasks = listOf(
            // 早晨任务
            TaskEntity(
                name = "晨间特别连接（1分钟）",
                description = "起床后蹲下来，眼神接触，说句暖的话。不催、不讲任务。",
                groupType = "MORNING",
                priority = "CORE",
                sortOrder = 1
            ),
            TaskEntity(
                name = "惯例表引导",
                description = "指图问\"下一步是什么\"，不说\"快点\"。",
                groupType = "MORNING",
                priority = "CORE",
                sortOrder = 2
            ),
            // 日间任务
            TaskEntity(
                name = "特别时光（周二/周四）",
                description = "孩子主导活动，手机放一边，30分钟全情陪伴。",
                groupType = "DAY",
                priority = "BONUS",
                sortOrder = 3
            ),
            TaskEntity(
                name = "描述式鼓励（至少1次）",
                description = "看到具体行为就说出来，不说【真棒】，说【我注意到你……】",
                groupType = "DAY",
                priority = "CORE",
                sortOrder = 4
            ),
            TaskEntity(
                name = "情绪优先于任务",
                description = "出现不配合时，先说【你看起来很烦】，等情绪稳了再谈事情。",
                groupType = "DAY",
                priority = "CORE",
                sortOrder = 5
            ),
            // 晚间任务
            TaskEntity(
                name = "睡前连接（5分钟）",
                description = "躺在身边聊今天，只听不评价。",
                groupType = "EVENING",
                priority = "CORE",
                sortOrder = 6
            ),
            TaskEntity(
                name = "写入家庭会议册",
                description = "今天遇到的矛盾或重复问题，记下来备用。",
                groupType = "EVENING",
                priority = "BONUS",
                sortOrder = 7
            ),
            // 每周任务
            TaskEntity(
                name = "家庭会议（周日）",
                description = "固定的家庭会议时间，感谢、吐槽、计划都谈。",
                groupType = "WEEKLY",
                priority = "CORE",
                sortOrder = 8
            )
        )
        defaultTasks.forEach { taskDao.insertTask(it) }

        // Initialize default phrases
        val defaultPhrases = listOf(
            // 鼓励类
            PhraseEntity(
                category = "encourage",
                title = "描述式鼓励",
                content = "我注意到你……（具体行为）\n这让我感到……（感受）",
                example = "我注意到你自己穿好了袜子，这让我觉得很惊喜！"
            ),
            PhraseEntity(
                category = "encourage",
                title = "感谢表达",
                content = "谢谢你……（具体行为）\n因为……（影响）",
                example = "谢谢你等我吃完饭再一起收拾，你让我觉得很被尊重。"
            ),
            PhraseEntity(
                category = "encourage",
                title = "能力认可",
                content = "你在这方面越来越擅长了……",
                example = "你画画的时候越来越有耐心了，颜色搭配得越来越好看。"
            ),
            // 情绪冲突类
            PhraseEntity(
                category = "emotion",
                title = "情绪确认",
                content = "你看起来……（情绪）\n我能帮你吗？",
                example = "你看起来很沮丧，需要我抱抱你吗？"
            ),
            PhraseEntity(
                category = "emotion",
                title = "情绪映射",
                content = "如果我是你，我可能也会觉得……（情绪）",
                example = "如果我是你，玩具被拿走了也会很生气。"
            ),
            // 大人犯错类
            PhraseEntity(
                category = "adult_mistake",
                title = "道歉表达",
                content = "我刚才……（行为）\n这让你……（感受）\n对不起，我下次会……（改进）",
                example = "我刚才对你大声说话了，这一定让你很不舒服。对不起，我下次会先深呼吸。"
            ),
            PhraseEntity(
                category = "adult_mistake",
                title = "修复时刻",
                content = "我能做些什么让你感觉好一点？",
                example = "我知道刚才批评你让你难过了。我能做些什么让你感觉好一点？"
            ),
            // 孩子犯错类
            PhraseEntity(
                category = "child_mistake",
                title = "非惩罚性引导",
                content = "事情已经发生了。\n现在我们可以怎么做？",
                example = "杯子摔碎了，没关系，我们先一起收拾碎片，下次可以怎么做让它不摔？"
            ),
            PhraseEntity(
                category = "child_mistake",
                title = "分离行为与人格",
                content = "你做了一件……的事，但这不代表你是……的人",
                example = "你打了妹妹，这是不对的行为，但我们依然爱你，下次可以用语言表达。"
            )
        )
        defaultPhrases.forEach { phraseDao.insertPhrase(it) }
    }

    @Provides
    fun provideTaskDao(database: AppDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideCheckinDao(database: AppDatabase): CheckinDao = database.checkinDao()

    @Provides
    fun providePhraseDao(database: AppDatabase): PhraseDao = database.phraseDao()

    @Provides
    fun providePhaseDao(database: AppDatabase): PhaseDao = database.phaseDao()

    @Provides
    fun provideObservationDao(database: AppDatabase): ObservationDao = database.observationDao()
}
