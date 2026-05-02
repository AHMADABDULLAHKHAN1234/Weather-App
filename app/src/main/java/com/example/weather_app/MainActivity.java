package com.example.weather_app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainActivity extends AppCompatActivity {

    EditText etCity;
    Button btnSearch;
    ProgressBar progressBar;
    LinearLayout weatherCard;
    TextView tvCity, tvTemp, tvDescription, tvHumidity, tvWind, tvError;

    private static final String API_KEY = "754679555e06d4ce3a1f1384f664e236";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCity        = findViewById(R.id.etCity);
        btnSearch     = findViewById(R.id.btnSearch);
        progressBar   = findViewById(R.id.progressBar);
        weatherCard   = findViewById(R.id.weatherCard);
        tvCity        = findViewById(R.id.tvCity);
        tvTemp        = findViewById(R.id.tvTemp);
        tvDescription = findViewById(R.id.tvDescription);
        tvHumidity    = findViewById(R.id.tvHumidity);
        tvWind        = findViewById(R.id.tvWind);
        tvError       = findViewById(R.id.tvError);

        btnSearch.setOnClickListener(v -> {
            String city = etCity.getText().toString().trim();
            if (city.isEmpty()) {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show();
                return;
            }
            fetchWeather(city);
        });
    }

    private void fetchWeather(String city) {
        progressBar.setVisibility(View.VISIBLE);
        weatherCard.setVisibility(View.GONE);
        tvError.setVisibility(View.GONE);
        btnSearch.setEnabled(false);

        WeatherApi api = RetrofitClient.getInstance().create(WeatherApi.class);
        Call<WeatherResponse> call = api.getWeather(city, API_KEY, "metric");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnSearch.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse data = response.body();

                    tvCity.setText(" " + data.name);
                    tvTemp.setText((int) data.main.temp + "°C");
                    tvDescription.setText(data.weather.get(0).description.toUpperCase());
                    tvHumidity.setText(" Humidity: " + data.main.humidity + "%");
                    tvWind.setText("🌬 Wind: " + data.wind.speed + " m/s");

                    weatherCard.setVisibility(View.VISIBLE);
                } else {
                    tvError.setText(" City not found. Try again.");
                    tvError.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSearch.setEnabled(true);
                tvError.setText("Network error: " + t.getMessage());
                tvError.setVisibility(View.VISIBLE);
            }
        });
    }
}