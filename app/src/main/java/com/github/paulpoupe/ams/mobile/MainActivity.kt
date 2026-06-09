package com.github.paulpoupe.ams.mobile
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.paulpoupe.ams.mobile.data.ApiClient
import com.github.paulpoupe.ams.mobile.data.DeviceRegistrationRequest
import com.github.paulpoupe.ams.mobile.data.SoundEventRequest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AMSSensorApp()
        }
    }
}

@Composable
fun AMSSensorApp() {
    var serverStatus by remember { mutableStateOf("Oczekuje na akcję...") }
    var registeredDeviceId by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {

                Text(
                    text = "Status serwera: $serverStatus",
                    style = MaterialTheme.typography.bodyLarge
                )

                if (registeredDeviceId != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Moje ID:", color = MaterialTheme.colorScheme.primary)
                    Text(text = "$registeredDeviceId", color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // PRZYCISK 1: Health
                Button(
                    onClick = {
                        serverStatus = "Sprawdzanie połączenia..."
                        coroutineScope.launch {
                            try {
                                // Tutaj wywołujemy Waszą metodę GET (nazwa zależy od tego, jak ją nazwałyście w ApiClient, np. getHealth)
                                val response = ApiClient.amsApi.checkHealth()
                                serverStatus = "Połączono pomyślnie!"
                            } catch (e: Exception) {
                                serverStatus = "Błąd połączenia z serwerem!"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sprawdź połączenie (/api/health)")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // PRZYCISK 2: Rejestracja
                Button(
                    onClick = {
                        serverStatus = "Rejestracja w toku..."
                        coroutineScope.launch {
                            try {
                                val request = DeviceRegistrationRequest(
                                    name = "Aplikacja Testowa (Symulator)",
                                    tag = "mobile",
                                    lat = 52.2297,
                                    lon = 21.0122
                                )
                                val response = ApiClient.amsApi.registerDevice(request)
                                registeredDeviceId = response.id
                                serverStatus = "Zarejestrowano pomyślnie!"
                            } catch (e: Exception) {
                                serverStatus = "Błąd rejestracji urządzenia"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Zarejestruj czujnik w bazie")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // PRZYCISK 3: Testowe wysłanie dźwięku
                Button(
                    onClick = {
                        if (registeredDeviceId == null) {
                            serverStatus = "Najpierw musisz zarejestrować czujnik!"
                            return@Button
                        }

                        serverStatus = "Wysyłanie danych testowych..."
                        coroutineScope.launch {
                            try {
                                val eventRequest = SoundEventRequest(
                                    event_time_ns = System.currentTimeMillis() * 1000000,
                                    peak_level = 0.95f,   // Udajemy bardzo głośny huk
                                    rms_level = 0.5f,
                                    classification = "impulse",
                                    noise_floor = 0.1f
                                )
                                val response = ApiClient.amsApi.sendSoundEvent(registeredDeviceId!!, eventRequest)
                                serverStatus = "Sukces! Wysłano alarm ID: ${response.id}"
                            } catch (e: Exception) {
                                serverStatus = "Błąd wysyłania: ${e.message}"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Wyślij testowe zdarzenie dźwiękowe")
                }
            }
        }
    }
}