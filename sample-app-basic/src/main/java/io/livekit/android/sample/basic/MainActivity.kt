package io.livekit.android.sample.basic

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import io.livekit.android.LiveKit
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.renderer.SurfaceViewRenderer
import io.livekit.android.renderer.TextureViewRenderer
import io.livekit.android.room.Room
import io.livekit.android.room.track.LocalVideoTrack
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoTrack
import io.livekit.android.token.TokenSource
import io.livekit.android.token.TokenRequestOptions
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var room: Room

    private var microphoneEnabled = true
    private var cameraEnabled = true

    private lateinit var muteButton: Button
    private lateinit var cameraButton: Button
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        room = LiveKit.create(applicationContext)

        room.initVideoRenderer(
            findViewById<SurfaceViewRenderer>(R.id.renderer)
        )

        room.initVideoRenderer(
            findViewById<TextureViewRenderer>(R.id.local_camera)
        )

        muteButton = findViewById(R.id.muteButton)
        cameraButton = findViewById(R.id.cameraButton)
        statusText = findViewById(R.id.statusText)

        setupCallControls()

        requestNeededPermissions {
            connectToRoom()
        }
    }

    private fun setupCallControls() {

        muteButton.setOnClickListener {
            lifecycleScope.launch {
                try {
                    microphoneEnabled = !microphoneEnabled

                    room.localParticipant.setMicrophoneEnabled(
                        microphoneEnabled
                    )

                    muteButton.text =
                        if (microphoneEnabled) "Mute" else "Unmute"

                } catch (e: Exception) {
                    Log.e("MainActivity", "Microphone error", e)
                    microphoneEnabled = !microphoneEnabled
                }
            }
        }

        cameraButton.setOnClickListener {
            lifecycleScope.launch {
                try {
                    cameraEnabled = !cameraEnabled

                    room.localParticipant.setCameraEnabled(
                        cameraEnabled
                    )

                    cameraButton.text =
                        if (cameraEnabled) "Camera Off" else "Camera On"

                } catch (e: Exception) {
                    Log.e("MainActivity", "Camera error", e)
                    cameraEnabled = !cameraEnabled
                }
            }
        }

        findViewById<Button>(R.id.endCallButton).setOnClickListener {
            room.disconnect()
            finish()
        }
    }

    private fun connectToRoom() {
        lifecycleScope.launch {

            try {
                statusText.text = "Connecting..."

                val tokenSource =
                    TokenSource.fromDevelopmentTokenServer(
                        "myvideocall-x2kfsh"
                    )

                val credentials = tokenSource.fetch(
                    TokenRequestOptions(
                        roomName = "my-video-room",
                        participantName = "Android User"
                    )
                ).getOrThrow()

                launch {
                    room.events.collect { event ->
                        when (event) {
                            is RoomEvent.TrackSubscribed ->
                                onTrackSubscribed(event)

                            else -> {}
                        }
                    }
                }

                room.connect(
                    credentials.serverUrl,
                    credentials.participantToken
                )

                statusText.text = "Connected"

                val localParticipant = room.localParticipant

                localParticipant.setMicrophoneEnabled(true)
                localParticipant.setCameraEnabled(true)

                val localTrack =
                    localParticipant.getTrackPublication(
                        Track.Source.CAMERA
                    )?.track as? LocalVideoTrack

                if (localTrack != null) {
                    attachLocalVideo(localTrack)
                }

                val remoteVideoTrack =
                    room.remoteParticipants.values.firstOrNull()
                        ?.getTrackPublication(Track.Source.CAMERA)
                        ?.track as? VideoTrack

                if (remoteVideoTrack != null) {
                    attachVideo(remoteVideoTrack)
                }

            } catch (e: Exception) {
                Log.e("MainActivity", "LiveKit connection failed", e)

                statusText.text = "Connection failed"

                Toast.makeText(
                    this@MainActivity,
                    "Connection failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun onTrackSubscribed(event: RoomEvent.TrackSubscribed) {
        val track = event.track

        if (track is VideoTrack) {
            attachVideo(track)
        }
    }

    private fun attachVideo(videoTrack: VideoTrack) {
        videoTrack.addRenderer(
            findViewById<SurfaceViewRenderer>(R.id.renderer)
        )

        findViewById<View>(R.id.progress).visibility = View.GONE
    }

    private fun attachLocalVideo(videoTrack: VideoTrack) {
        videoTrack.addRenderer(
            findViewById<TextureViewRenderer>(R.id.local_camera)
        )
    }

    private fun requestNeededPermissions(
        onHasPermissions: () -> Unit
    ) {
        val requestPermissionLauncher =
            registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { grants ->

                var hasDenied = false

                for (grant in grants.entries) {
                    if (!grant.value) {
                        Toast.makeText(
                            this,
                            "Missing permission: ${grant.key}",
                            Toast.LENGTH_SHORT
                        ).show()

                        hasDenied = true
                    }
                }

                if (!hasDenied) {
                    onHasPermissions()
                }
            }

        val neededPermissions = listOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA
        ).filter {
            ContextCompat.checkSelfPermission(this, it) ==
                PackageManager.PERMISSION_DENIED
        }.toTypedArray()

        if (neededPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(neededPermissions)
        } else {
            onHasPermissions()
        }
    }

    override fun onDestroy() {
        room.disconnect()
        super.onDestroy()
    }
}￼Enterpackage io.livekit.android.sample.basic

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import io.livekit.android.LiveKit
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.renderer.SurfaceViewRenderer
import io.livekit.android.renderer.TextureViewRenderer
import io.livekit.android.room.Room
import io.livekit.android.room.track.LocalVideoTrack
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoTrack
import io.livekit.android.token.TokenSource
import io.livekit.android.token.TokenRequestOptions
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var room: Room

    private var microphoneEnabled = true
    private var cameraEnabled = true

    private lateinit var muteButton: Button
    private lateinit var cameraButton: Button
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

  room = LiveKit.create(applicationContext)

        room.initVideoRenderer(
            findViewById<SurfaceViewRenderer>(R.id.renderer)
        )

        room.initVideoRenderer(
            findViewById<TextureViewRenderer>(R.id.local_camera)
        )

        muteButton = findViewById(R.id.muteButton)
        cameraButton = findViewById(R.id.cameraButton)
        statusText = findViewById(R.id.statusText)

        setupCallControls()

        requestNeededPermissions {
            connectToRoom()
        }
    }

    private fun setupCallControls() {

        muteButton.setOnClickListener {
            lifecycleScope.launch {
                try {
                    microphoneEnabled = !microphoneEnabled

                    room.localParticipant.setMicrophoneEnabled(
                        microphoneEnabled
                    )

                    muteButton.text =
                        if (microphoneEnabled) "Mute" else "Unmute"

                } catch (e: Exception) {
                    Log.e("MainActivity", "Microphone error", e)
                    microphoneEnabled = !microphoneEnabled
                }
            }
        }

        cameraButton.setOnClickListener {
            lifecycleScope.launch {
                try {
                    cameraEnabled = !cameraEnabled

                    room.localParticipant.setCameraEnabled(
                        cameraEnabled
                    )

                    cameraButton.text =
                        if (cameraEnabled) "Camera Off" else "Camera On"

                } catch (e: Exception) {
                    Log.e("MainActivity", "Camera error", e)
                    cameraEnabled = !cameraEnabled
                }
            }
        }

        findViewById<Button>(R.id.endCallButton).setOnClickListener {
            room.disconnect()
            finish()
        }
    }

    private fun connectToRoom() {
        lifecycleScope.launch {

            try {
                statusText.text = "Connecting..."

                val tokenSource =
                    TokenSource.fromDevelopmentTokenServer(
                        "myvideocall-x2kfsh"
                    )

                val credentials = tokenSource.fetch(
                    TokenRequestOptions(
                        roomName = "my-video-room",
                        participantName = "Android User"
                    )
                ).getOrThrow()

                launch {
                    room.events.collect { event ->
                        when (event) {
                            is RoomEvent.TrackSubscribed ->
                                onTrackSubscribed(event)

                            else -> {}
                        }
                    }
                }

                room.connect(
                    credentials.serverUrl,
                    credentials.participantToken
                )

                statusText.text = "Connected"

                val localParticipant = room.localParticipant
