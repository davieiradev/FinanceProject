# WorkManager persists the fully qualified worker name across app updates.
-keep class br.edu.ifal.financeproject.VerificadorRecorrenciaWorker { public <init>(android.content.Context, androidx.work.WorkerParameters); }
