package com.example.eyez.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.eyez.data.database.AppDatabase
import com.example.eyez.data.model.CompletionLog
import com.example.eyez.data.model.DiagnosticResult
import com.example.eyez.data.model.Exercise
import com.example.eyez.data.model.Task
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Properties
import java.util.concurrent.TimeUnit
import javax.activation.DataHandler
import javax.activation.FileDataSource
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart

class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    data class BackupData(
        val exercises: List<Exercise>,
        val completionLogs: List<CompletionLog>,
        val tasks: List<Task>,
        val diagnosticResults: List<DiagnosticResult>
    )

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val database = AppDatabase.getDatabase(applicationContext)
            
            val exercises = database.exerciseDao().getAllExercisesSync()
            val completionLogs = database.completionDao().getAllLogsSync()
            val tasks = database.taskDao().getAllTasksSync()
            val diagnosticResults = database.diagnosticDao().getAllResultsSync()

            val backupData = BackupData(exercises, completionLogs, tasks, diagnosticResults)

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .add(com.example.eyez.data.database.LocalDateAdapter())
                .build()
            
            val adapter = moshi.adapter(BackupData::class.java)
            val jsonString = adapter.toJson(backupData)

            val backupFile = File(applicationContext.cacheDir, "eyez_backup.json")
            backupFile.writeText(jsonString)

            sendEmail(backupFile)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    private fun sendEmail(attachment: File) {
        // Credentials come from local.properties at build time (see README)
        val senderEmail = com.example.eyez.BuildConfig.BACKUP_SENDER_EMAIL
        val senderPassword = com.example.eyez.BuildConfig.BACKUP_SENDER_PASSWORD // Gmail App Password
        val recipientEmail = com.example.eyez.BuildConfig.BACKUP_RECIPIENT_EMAIL
        if (senderEmail.isBlank() || senderPassword.isBlank() || recipientEmail.isBlank()) return // email backup not configured

        val props = Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.host", "smtp.gmail.com")
            put("mail.smtp.port", "587")
        }

        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(senderEmail, senderPassword)
            }
        })

        try {
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(senderEmail))
                addRecipient(Message.RecipientType.TO, InternetAddress(recipientEmail))
                subject = "Eyez App Daily Backup"
                
                val messageBodyPart = MimeBodyPart().apply {
                    setText("Please find the attached daily backup for Eyez App.")
                }

                val attachmentBodyPart = MimeBodyPart().apply {
                    val source = FileDataSource(attachment)
                    dataHandler = DataHandler(source)
                    fileName = attachment.name
                }

                val multipart = MimeMultipart().apply {
                    addBodyPart(messageBodyPart)
                    addBodyPart(attachmentBodyPart)
                }

                setContent(multipart)
            }

            Transport.send(message)
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    companion object {
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresCharging(true)
                .setRequiredNetworkType(NetworkType.UNMETERED)
                .build()

            val backupRequest = PeriodicWorkRequestBuilder<BackupWorker>(24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "DailyBackup",
                ExistingPeriodicWorkPolicy.KEEP,
                backupRequest
            )
        }
    }
}
