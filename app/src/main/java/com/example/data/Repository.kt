package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SchoolRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val gradeDao = db.gradeDao()
    private val scheduleDao = db.scheduleDao()
    private val messageDao = db.messageDao()
    private val suggestionDao = db.suggestionDao()

    fun getAllUsers(): Flow<List<UserEntity>> = userDao.getAllUsers()
    fun getUsersAsFlow(role: String): Flow<List<UserEntity>> = userDao.getUsersAsFlow(role)
    suspend fun getUserById(id: String): UserEntity? = userDao.getUserById(id)
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun deleteUserById(userId: String) = userDao.deleteUserById(userId)

    fun getGradesForStudent(studentId: String): Flow<List<GradeEntity>> = gradeDao.getGradesForStudent(studentId)
    fun getAllGrades(): Flow<List<GradeEntity>> = gradeDao.getAllGrades()
    suspend fun insertGrade(grade: GradeEntity) = gradeDao.insertGrade(grade)
    suspend fun deleteGradeById(gradeId: Int) = gradeDao.deleteGradeById(gradeId)

    fun getScheduleForClass(major: String, gradeLevel: String): Flow<List<ScheduleEntity>> = 
        scheduleDao.getScheduleForClass(major, gradeLevel)
    fun getAllSchedules(): Flow<List<ScheduleEntity>> = scheduleDao.getAllSchedules()
    suspend fun insertSchedule(schedule: ScheduleEntity) = scheduleDao.insertSchedule(schedule)
    suspend fun deleteScheduleById(id: Int) = scheduleDao.deleteScheduleById(id)

    fun getMessagesForUser(userId: String, role: String): Flow<List<MessageEntity>> = 
        messageDao.getMessagesForUser(userId, role)
    fun getAllMessages(): Flow<List<MessageEntity>> = messageDao.getAllMessages()
    suspend fun insertMessage(message: MessageEntity) = messageDao.insertMessage(message)

    fun getAllSuggestions(): Flow<List<SuggestionEntity>> = suggestionDao.getAllSuggestions()
    suspend fun insertSuggestion(suggestion: SuggestionEntity) = suggestionDao.insertSuggestion(suggestion)
    suspend fun deleteSuggestionById(id: Int) = suggestionDao.deleteSuggestionById(id)

    suspend fun seedIfNeeded() {
        withContext(Dispatchers.IO) {
            val students = userDao.getAllStudents()
            if (students.isEmpty()) {
                // Seed Users
                userDao.insertUser(UserEntity("admin", "سرکار خانم مریم کمالی (مدیریت هنرستان)", "ADMIN", "123"))
                
                userDao.insertUser(UserEntity("1001", "زهرا رضایی", "STUDENT", "123", "کامپیوتر", "دهم"))
                userDao.insertUser(UserEntity("1002", "فاطمه حسینی", "STUDENT", "123", "کامپیوتر", "یازدهم"))
                userDao.insertUser(UserEntity("1003", "یسنا عباسی", "STUDENT", "123", "کامپیوتر", "دوازدهم"))
                userDao.insertUser(UserEntity("1004", "مریم مرادی", "STUDENT", "123", "حسابداری", "دوازدهم"))
                
                userDao.insertUser(UserEntity("2001", "خانم مهندس الهام جلالی", "TEACHER", "123", "کامپیوتر"))
                userDao.insertUser(UserEntity("2002", "خانم مریم احمدی", "TEACHER", "123", "حسابداری"))
                userDao.insertUser(UserEntity("2003", "خانم دکتر نرگس مهدوی", "TEACHER", "123", "عمومی"))

                // Seed Schedules
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "دهم", "شنبه", "08:00 - 09:30", "ریاضی عمومی ۱", "خانم دکتر مهدوی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "دهم", "شنبه", "10:00 - 11:30", "طراحی وب و تولید محتوا", "خانم مهندس الهام جلالی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "دهم", "یکشنبه", "08:00 - 09:30", "کارگاه رایانه دهم", "خانم مهندس الهام جلالی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "یازدهم", "دوشنبه", "08:00 - 09:30", "پیاده سازی سیستم های اطلاعاتی", "خانم مهندس الهام جلالی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "یازدهم", "دوشنبه", "10:00 - 11:30", "توسعه برنامه سازی و پایگاه داده", "خانم مهندس الهام جلالی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "دوازدهم", "چهارشنبه", "08:00 - 09:30", "نصب و نگهداری شبکه و سخت افزار", "خانم مهندس الهام جلالی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "کامپیوتر", "دوازدهم", "چهارشنبه", "10:00 - 11:30", "دانش فنی تخصصی کامپیوتر", "خانم مهندس الهام جلالی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "حسابداری", "دوازدهم", "شنبه", "08:00 - 09:30", "اصول حسابداری ۲", "خانم مریم احمدی"))
                scheduleDao.insertSchedule(ScheduleEntity(0, "حسابداری", "دوازدهم", "یکشنبه", "10:00 - 11:30", "کارهای عملی حسابداری دفتری", "خانم مریم احمدی"))

                // Seed Grades
                gradeDao.insertGrade(GradeEntity(0, "1001", "زهرا رضایی", "ریاضی عمومی ۱", 17.5, "مستمر نوبت اول", "1405/02/10", "2003"))
                gradeDao.insertGrade(GradeEntity(0, "1001", "زهرا رضایی", "طراحی وب و تولید محتوا", 19.0, "مستمر نوبت اول", "1405/02/12", "2001"))
                gradeDao.insertGrade(GradeEntity(0, "1001", "زهرا رضایی", "کارگاه رایانه دهم", 20.0, "نوبت اول", "1405/03/15", "2001"))
                gradeDao.insertGrade(GradeEntity(0, "1002", "فاطمه حسینی", "پیاده سازی سیستم های اطلاعاتی", 16.5, "مستمر نوبت اول", "1405/02/20", "2001"))
                gradeDao.insertGrade(GradeEntity(0, "1002", "فاطمه حسینی", "توسعه برنامه سازی و پایگاه داده", 18.0, "نوبت اول", "1405/03/15", "2001"))
                gradeDao.insertGrade(GradeEntity(0, "1003", "يسنا عباسی", "نصب و نگهداری شبکه و سخت افزار", 19.5, "نوبت اول", "1405/03/18", "2001"))
                gradeDao.insertGrade(GradeEntity(0, "1004", "مریم مرادی", "اصول حسابداری ۲", 15.0, "نوبت اول", "1405/03/15", "2002"))

                // Seed Messages
                messageDao.insertMessage(MessageEntity(0, "admin", "مرور کمالی (مدیریت هنرستان)", "ADMIN", "ALL_STUDENTS", "هنرجویان عزیز", "سلام؛ امتحانات نوبت اول هنرستان پاپلی خلعت بری از هفته آینده به صورت حضوری برگزار می‌گردد."))
                messageDao.insertMessage(MessageEntity(0, "admin", "مرور کمالی (مدیریت هنرستان)", "ADMIN", "ALL_TEACHERS", "همکاران گرامی", "سلام؛ لطفاً کلیه نمرات مستمر مهر و آذر ماه هنرجویان را تا پایان این هفته در سیستم ثبت نمایید."))
                messageDao.insertMessage(MessageEntity(0, "1001", "زهرا رضایی", "STUDENT", "admin", "سرکار خانم مریم کمالی (مدیریت هنرستان)", "سلام خانم مدیر، خسته نباشید. کارگاه شماره ۳ تا چند روز تعطیل هست؟"))
                messageDao.insertMessage(MessageEntity(0, "admin", "سرکار خانم مریم کمالی (مدیریت هنرستان)", "ADMIN", "1001", "زهرا رضایی", "سلام زهرای عزیز، کارگاه ۳ در حال بروزرسانی سیستم‌عامل‌ها جهت بهره‌برداری شما عزیزان است و از شنبه مجدد دایر خواهد بود."))

                // Seed Suggestions
                suggestionDao.insertSuggestion(SuggestionEntity(0, "ناشناس", "منوی گرم بوفه", "لطفا بوفه مدرسه برای ناهار آش رشته یا عدسی و ساندویچ گرم بیاره. ممنون."))
                suggestionDao.insertSuggestion(SuggestionEntity(0, "زهرا رضایی", "اینترنت کارگاه ۲", "سرعت اینترنت داخل کارگاه دوم کنده و نمی‌تونیم مخزن پروژه‌هامون رو دانلود کنیم. لطفا بررسی بفرمایید با تشکر."))
            }
        }
    }
}
