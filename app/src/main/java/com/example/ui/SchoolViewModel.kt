package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ScreenState {
    object Login : ScreenState()
    object StudentDashboard : ScreenState()
    object TeacherDashboard : ScreenState()
    object AdminDashboard : ScreenState()
}

sealed class LoginStatus {
    object Idle : LoginStatus()
    object Checking : LoginStatus()
    data class Success(val user: UserEntity) : LoginStatus()
    data class Failure(val error: String) : LoginStatus()
}

sealed class RegisterStatus {
    object Idle : RegisterStatus()
    object Checking : RegisterStatus()
    object Success : RegisterStatus()
    data class Failure(val error: String) : RegisterStatus()
}

class SchoolViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    private val _registerStatus = MutableStateFlow<RegisterStatus>(RegisterStatus.Idle)
    val registerStatus: StateFlow<RegisterStatus> = _registerStatus.asStateFlow()

    fun setRegisterStatusIdle() {
        _registerStatus.value = RegisterStatus.Idle
    }

    fun registerStudent(id: String, name: String, pass: String, major: String, gradeLevel: String) {
        viewModelScope.launch {
            _registerStatus.value = RegisterStatus.Checking
            val trimmedId = id.trim()
            val trimmedName = name.trim()
            val trimmedPass = pass.trim()
            
            if (trimmedId.isEmpty() || trimmedName.isEmpty() || trimmedPass.isEmpty() || major.isEmpty() || gradeLevel.isEmpty()) {
                _registerStatus.value = RegisterStatus.Failure("لطفاً همۀ فیلدهای دانش‌آموز را تکمیل کنید.")
                return@launch
            }
            // Student ID pattern validation (e.g., must be a number, or just unique)
            val existing = repository.getUserById(trimmedId)
            if (existing != null) {
                _registerStatus.value = RegisterStatus.Failure("کد یا شماره هنرجویی ($trimmedId) قبلاً در سیستم ثبت شده است.")
                return@launch
            }
            val studentUser = UserEntity(
                id = trimmedId,
                name = trimmedName,
                role = "STUDENT",
                password = trimmedPass,
                major = major,
                gradeLevel = gradeLevel
            )
            repository.insertUser(studentUser)
            _registerStatus.value = RegisterStatus.Success
        }
    }

    fun registerTeacher(id: String, name: String, pass: String, major: String) {
        viewModelScope.launch {
            _registerStatus.value = RegisterStatus.Checking
            val trimmedId = id.trim()
            val trimmedName = name.trim()
            val trimmedPass = pass.trim()
            
            if (trimmedId.isEmpty() || trimmedName.isEmpty() || trimmedPass.isEmpty() || major.isEmpty()) {
                _registerStatus.value = RegisterStatus.Failure("لطفاً همۀ فیلدهای معلم را تکمیل کنید.")
                return@launch
            }
            val existing = repository.getUserById(trimmedId)
            if (existing != null) {
                _registerStatus.value = RegisterStatus.Failure("کد پرسنلی یا گذرواژه ($trimmedId) قبلاً ثبت شده است.")
                return@launch
            }
            val teacherUser = UserEntity(
                id = trimmedId,
                name = trimmedName,
                role = "TEACHER",
                password = trimmedPass,
                major = major,
                gradeLevel = ""
            )
            repository.insertUser(teacherUser)
            _registerStatus.value = RegisterStatus.Success
        }
    }

    fun registerAdmin(id: String, name: String, pass: String) {
        viewModelScope.launch {
            _registerStatus.value = RegisterStatus.Checking
            val trimmedId = id.trim()
            val trimmedName = name.trim()
            val trimmedPass = pass.trim()
            
            if (trimmedId.isEmpty() || trimmedName.isEmpty() || trimmedPass.isEmpty()) {
                _registerStatus.value = RegisterStatus.Failure("لطفاً همۀ فیلدهای مدیر را تکمیل کنید.")
                return@launch
            }
            val existing = repository.getUserById(trimmedId)
            if (existing != null) {
                _registerStatus.value = RegisterStatus.Failure("کد مدیریت ($trimmedId) قبلاً ثبت شده است.")
                return@launch
            }
            val adminUser = UserEntity(
                id = trimmedId,
                name = trimmedName,
                role = "ADMIN",
                password = trimmedPass,
                major = "",
                gradeLevel = ""
            )
            repository.insertUser(adminUser)
            _registerStatus.value = RegisterStatus.Success
        }
    }


    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentScreen = MutableStateFlow<ScreenState>(ScreenState.Login)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _loginStatus = MutableStateFlow<LoginStatus>(LoginStatus.Idle)
    val loginStatus: StateFlow<LoginStatus> = _loginStatus.asStateFlow()

    fun setScreen(screen: ScreenState) {
        _currentScreen.value = screen
    }

    fun setLoginStatusIdle() {
        _loginStatus.value = LoginStatus.Idle
        _loginError.value = null
    }

    fun setUser(user: UserEntity?) {
        _currentUser.value = user
    }

    // Reactive streams from Repository
    val allUsers = repository.getAllUsers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val students = repository.getUsersAsFlow("STUDENT").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val teachers = repository.getUsersAsFlow("TEACHER").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val studentGrades = _currentUser.flatMapLatest { user ->
        if (user != null && user.role == "STUDENT") {
            repository.getGradesForStudent(user.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGrades = repository.getAllGrades().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val classSchedules = _currentUser.flatMapLatest { user ->
        if (user != null && user.role == "STUDENT") {
            repository.getScheduleForClass(user.major, user.gradeLevel)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSchedules = repository.getAllSchedules().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val userMessages = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getAllMessages().map { messages ->
                messages.filter { msg ->
                    msg.senderId == user.id ||
                    msg.receiverId == user.id ||
                    msg.receiverId == "ALL" ||
                    (msg.receiverId == "ALL_STUDENTS" && user.role == "STUDENT") ||
                    (msg.receiverId == "ALL_TEACHERS" && user.role == "TEACHER") ||
                    (user.role == "STUDENT" && msg.receiverId == "GROUP_${user.gradeLevel}_${user.major}") ||
                    (user.role == "TEACHER" && (msg.senderId == user.id || msg.receiverId.startsWith("GROUP_")))
                }
            }
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages = repository.getAllMessages().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSuggestions = repository.getAllSuggestions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun login(id: String, pass: String) {
        viewModelScope.launch {
            _loginStatus.value = LoginStatus.Checking
            _loginError.value = null
            val user = repository.getUserById(id.trim())
            if (user != null && user.password == pass.trim()) {
                _currentUser.value = user
                _loginStatus.value = LoginStatus.Success(user)
            } else {
                val err = "کد کاربری یا رمز عبور اشتباه است."
                _loginError.value = err
                _loginStatus.value = LoginStatus.Failure(err)
            }
        }
    }

    fun loginWithRole(id: String, pass: String, expectedRole: String) {
        viewModelScope.launch {
            _loginStatus.value = LoginStatus.Checking
            _loginError.value = null
            val user = repository.getUserById(id.trim())
            if (user != null && user.password == pass.trim() && user.role == expectedRole) {
                _currentUser.value = user
                _loginStatus.value = LoginStatus.Success(user)
            } else {
                val roleName = when (expectedRole) {
                    "STUDENT" -> "دانش‌آموز"
                    "TEACHER" -> "معلم"
                    else -> "مدیر"
                }
                val err = "کد کاربری یا رمز عبور اشتباه است، یا با نقش ($roleName) مطابقت ندارد."
                _loginError.value = err
                _loginStatus.value = LoginStatus.Failure(err)
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
        _loginStatus.value = LoginStatus.Idle
        _currentScreen.value = ScreenState.Login
    }

    fun addGrade(studentId: String, studentName: String, subjectName: String, score: Double, term: String) {
        viewModelScope.launch {
            val teacher = _currentUser.value ?: return@launch
            val dateStr = "1405/04/02"
            val grade = GradeEntity(
                studentId = studentId,
                studentName = studentName,
                subjectName = subjectName,
                score = score,
                term = term,
                date = dateStr,
                addedByTeacherId = teacher.id
            )
            repository.insertGrade(grade)
        }
    }

    fun deleteGrade(gradeId: Int) {
        viewModelScope.launch {
            repository.deleteGradeById(gradeId)
        }
    }

    fun sendMessage(receiverId: String, receiverName: String, content: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val msg = MessageEntity(
                senderId = user.id,
                senderName = user.name,
                senderRole = user.role,
                receiverId = receiverId,
                receiverName = receiverName,
                content = content
            )
            repository.insertMessage(msg)
        }
    }

    fun submitSuggestion(title: String, content: String, isAnonymous: Boolean) {
        viewModelScope.launch {
            val name = if (isAnonymous) "ناشناس" else (_currentUser.value?.name ?: "مهمان")
            val sug = SuggestionEntity(
                senderName = name,
                title = title,
                content = content
            )
            repository.insertSuggestion(sug)
        }
    }

    fun deleteSuggestion(id: Int) {
        viewModelScope.launch {
            repository.deleteSuggestionById(id)
        }
    }

    fun registerUser(user: UserEntity) {
        viewModelScope.launch {
            repository.insertUser(user)
        }
    }

    fun removeUser(userId: String) {
        viewModelScope.launch {
            repository.deleteUserById(userId)
        }
    }

    fun addSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            repository.insertSchedule(schedule)
        }
    }

    fun deleteSchedule(id: Int) {
        viewModelScope.launch {
            repository.deleteScheduleById(id)
        }
    }
}
