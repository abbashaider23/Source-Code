package com.example.secureclinic.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await
import java.util.UUID

interface DataRepository {
    val data: Flow<List<String>>
    val userProfile: StateFlow<UserProfile>
    val labReports: StateFlow<List<LabReport>>
    val appointments: StateFlow<List<Appointment>>
    val chatMessages: StateFlow<Map<String, List<ChatMessage>>>
    val doctors: StateFlow<List<Doctor>>
    val notifications: StateFlow<List<NotificationAlert>>
    val isLoading: StateFlow<Boolean>

    suspend fun login(emailOrPhone: String, password: String): Boolean
    suspend fun register(name: String, email: String, phone: String, password: String): Boolean
    suspend fun resetPassword(email: String): Boolean
    suspend fun loginWithBiometrics(): Boolean
    suspend fun updateProfile(name: String, email: String, phone: String)
    suspend fun toggleBiometrics(enabled: Boolean)
    suspend fun toggle2FA(enabled: Boolean)
    suspend fun downloadReport(reportId: String)
    suspend fun bookAppointment(doctorName: String, specialty: String, date: String, time: String, reminder: Boolean)
    suspend fun cancelAppointment(appointmentId: String)
    suspend fun rescheduleAppointment(appointmentId: String, newDate: String, newTime: String)
    suspend fun sendChatMessage(doctorName: String, content: String, isFile: Boolean = false, fileName: String? = null)
    suspend fun markAllNotificationsAsRead()
}

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultDataRepository : DataRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _isLoading = MutableStateFlow(false)
    override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val currentUser = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.stateIn(scope, SharingStarted.Eagerly, auth.currentUser)

    override val userProfile: StateFlow<UserProfile> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(UserProfile())
        else callbackFlow {
            val listener = db.collection("users").document(user.uid)
                .addSnapshotListener { snapshot, _ ->
                    val profile = snapshot?.toObject(UserProfile::class.java) ?: UserProfile()
                    trySend(profile)
                }
            awaitClose { listener.remove() }
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), UserProfile())

    override val data: Flow<List<String>> = userProfile.map { listOf(it.name) }

    override val labReports: StateFlow<List<LabReport>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList())
        else callbackFlow {
            val listener = db.collection("reports")
                .whereEqualTo("userId", user.uid)
                .addSnapshotListener { snapshot, _ ->
                    val reports = snapshot?.toObjects(LabReport::class.java) ?: emptyList()
                    trySend(reports)
                }
            awaitClose { listener.remove() }
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    override val appointments: StateFlow<List<Appointment>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList())
        else callbackFlow {
            val listener = db.collection("appointments")
                .whereEqualTo("userId", user.uid)
                .addSnapshotListener { snapshot, _ ->
                    val apts = snapshot?.toObjects(Appointment::class.java) ?: emptyList()
                    trySend(apts)
                }
            awaitClose { listener.remove() }
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    override val doctors: StateFlow<List<Doctor>> = callbackFlow {
        val listener = db.collection("doctors")
            .addSnapshotListener { snapshot, _ ->
                val docs = snapshot?.toObjects(Doctor::class.java) ?: emptyList()
                trySend(docs)
            }
        awaitClose { listener.remove() }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    override val notifications: StateFlow<List<NotificationAlert>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList())
        else callbackFlow {
            val listener = db.collection("notifications")
                .whereEqualTo("userId", user.uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, _ ->
                    val alerts = snapshot?.toObjects(NotificationAlert::class.java) ?: emptyList()
                    trySend(alerts)
                }
            awaitClose { listener.remove() }
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    override val chatMessages: StateFlow<Map<String, List<ChatMessage>>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyMap())
        else callbackFlow {
            val listener = db.collection("chats")
                .whereEqualTo("userId", user.uid)
                .addSnapshotListener { snapshot, _ ->
                    val rooms = snapshot?.toObjects(ChatRoom::class.java) ?: emptyList()
                    trySend(rooms.associate { it.doctorName to it.messages })
                }
            awaitClose { listener.remove() }
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyMap())

    override suspend fun login(emailOrPhone: String, password: String): Boolean {
        _isLoading.value = true
        return try {
            val email = if (emailOrPhone.contains("@")) emailOrPhone else {
                val snapshot = db.collection("users").whereEqualTo("phone", emailOrPhone).get().await()
                snapshot.documents.firstOrNull()?.getString("email") ?: emailOrPhone
            }
            auth.signInWithEmailAndPassword(email, password).await()
            true
        } catch (e: Exception) {
            false
        } finally {
            _isLoading.value = false
        }
    }

    override suspend fun register(name: String, email: String, phone: String, password: String): Boolean {
        _isLoading.value = true
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return false
            val profile = UserProfile(name = name, email = email, phone = phone)
            db.collection("users").document(user.uid).set(profile).await()
            true
        } catch (e: Exception) {
            false
        } finally {
            _isLoading.value = false
        }
    }

    override suspend fun resetPassword(email: String): Boolean {
        return try {
            auth.sendPasswordResetEmail(email).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun loginWithBiometrics(): Boolean {
        return auth.currentUser != null
    }

    override suspend fun updateProfile(name: String, email: String, phone: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update(
            mapOf("name" to name, "email" to email, "phone" to phone)
        ).await()
    }

    override suspend fun toggleBiometrics(enabled: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update("isBiometricEnabled", enabled).await()
    }

    override suspend fun toggle2FA(enabled: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update("is2faEnabled", enabled).await()
    }

    override suspend fun downloadReport(reportId: String) {
        val snapshot = db.collection("reports").whereEqualTo("id", reportId).get().await()
        snapshot.documents.firstOrNull()?.reference?.update("downloaded", true)?.await()
    }

    override suspend fun bookAppointment(doctorName: String, specialty: String, date: String, time: String, reminder: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        val appointmentId = UUID.randomUUID().toString()
        val appointment = Appointment(
            id = appointmentId,
            userId = uid,
            doctorName = doctorName,
            specialty = specialty,
            date = date,
            time = time,
            room = "Clinic - Room ${ (100..300).random() }",
            status = "Scheduled",
            isReminderEnabled = reminder
        )
        db.collection("appointments").document(appointmentId).set(appointment).await()

        val notificationId = UUID.randomUUID().toString()
        val notification = NotificationAlert(
            id = notificationId,
            userId = uid,
            title = "Appointment Confirmed",
            body = "Your visit with $doctorName on $date is confirmed.",
            timestamp = "Just now",
            isRead = false,
            type = "appointment"
        )
        db.collection("notifications").document(notificationId).set(notification).await()
    }

    override suspend fun cancelAppointment(appointmentId: String) {
        val snapshot = db.collection("appointments").whereEqualTo("id", appointmentId).get().await()
        snapshot.documents.firstOrNull()?.reference?.update("status", "Canceled")?.await()
    }

    override suspend fun rescheduleAppointment(appointmentId: String, newDate: String, newTime: String) {
        val snapshot = db.collection("appointments").whereEqualTo("id", appointmentId).get().await()
        snapshot.documents.firstOrNull()?.reference?.update(
            mapOf("date" to newDate, "time" to newTime)
        )?.await()
    }

    override suspend fun sendChatMessage(doctorName: String, content: String, isFile: Boolean, fileName: String?) {
        val uid = auth.currentUser?.uid ?: return
        val newMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            senderType = SenderType.PATIENT,
            content = content,
            time = "Just now",
            isUploadedFile = isFile,
            fileName = fileName
        )

        val roomSnapshot = db.collection("chats")
            .whereEqualTo("userId", uid)
            .whereEqualTo("doctorName", doctorName)
            .get().await()

        val roomDoc = roomSnapshot.documents.firstOrNull()
        if (roomDoc != null) {
            val room = roomDoc.toObject(ChatRoom::class.java)
            val messages = room?.messages?.toMutableList() ?: mutableListOf()
            messages.add(newMessage)
            roomDoc.reference.update("messages", messages).await()
        } else {
            val newRoom = ChatRoom(userId = uid, doctorName = doctorName, messages = listOf(newMessage))
            db.collection("chats").add(newRoom).await()
        }
    }

    override suspend fun markAllNotificationsAsRead() {
        val uid = auth.currentUser?.uid ?: return
        val snapshot = db.collection("notifications").whereEqualTo("userId", uid).get().await()
        db.runBatch { batch ->
            snapshot.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
        }.await()
    }
}
