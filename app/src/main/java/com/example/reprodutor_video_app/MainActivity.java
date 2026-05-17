package com.example.reprodutor_video_app;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private VideoView videoView;
    private SeekBar videoSeekBar;
    private TextView textTempo;
    private Spinner spinnerVideos;
    private ImageView btnPlay, btnPause;

    private Handler handler = new Handler();
    private Runnable runnable;

    private String[] videoTitles = {"Apresentação 1", "Apresentação 2", "Apresentação 3"};
    private int[] videoResources = {R.raw.videob, R.raw.videoa, R.raw.videoc};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicialização dos componentes
        videoView = findViewById(R.id.videoView);
        videoSeekBar = findViewById(R.id.videoSeekBar);
        textTempo = findViewById(R.id.textTempo);
        spinnerVideos = findViewById(R.id.spinnerVideos);
        btnPlay = findViewById(R.id.btnPlay);
        btnPause = findViewById(R.id.btnPause);

        // Configuração do Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, videoTitles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVideos.setAdapter(adapter);

        spinnerVideos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarVideo(videoResources[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Botões de controle
        btnPlay.setOnClickListener(v -> {
            videoView.start();
            atualizarProgresso();
        });

        btnPause.setOnClickListener(v -> {
            videoView.pause();
            handler.removeCallbacks(runnable);
        });

        // Configuração da SeekBar
        videoSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    videoView.seekTo(progress);
                    textTempo.setText(formatarTempo(progress) + " / " + formatarTempo(videoView.getDuration()));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Listener para quando o vídeo estiver pronto
        videoView.setOnPreparedListener(mp -> {
            videoSeekBar.setMax(videoView.getDuration());
            textTempo.setText("00:00 / " + formatarTempo(videoView.getDuration()));
        });

        videoView.setOnCompletionListener(mp -> {
            handler.removeCallbacks(runnable);
            videoSeekBar.setProgress(0);
            textTempo.setText("00:00 / " + formatarTempo(videoView.getDuration()));
        });
    }

    private void carregarVideo(int resId) {
        if (videoView.isPlaying()) {
            videoView.pause();
        }
        handler.removeCallbacks(runnable);
        
        String path = "android.resource://" + getPackageName() + "/" + resId;
        videoView.setVideoURI(Uri.parse(path));
        videoView.seekTo(1); // Para mostrar o primeiro frame
        videoSeekBar.setProgress(0);
    }

    private void atualizarProgresso() {
        runnable = new Runnable() {
            @Override
            public void run() {
                if (videoView.isPlaying()) {
                    int currentPosition = videoView.getCurrentPosition();
                    videoSeekBar.setProgress(currentPosition);
                    textTempo.setText(formatarTempo(currentPosition) + " / " + formatarTempo(videoView.getDuration()));
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(runnable, 0);
    }

    private String formatarTempo(int milissegundos) {
        int segundosTotais = milissegundos / 1000;
        int minutos = segundosTotais / 60;
        int segundos = segundosTotais % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
    }
}
