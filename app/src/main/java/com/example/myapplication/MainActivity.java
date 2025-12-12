package com.example.myapplication;

import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    EditText EditText;
    TextView CityName, Temperature, Description, Humidity, WindSpeed;
    Button Search;
    ImageView imageView;
    LottieAnimationView weatherAnimation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

       EditText = findViewById(R.id.EditText);
       CityName = findViewById(R.id.CityName);
       Temperature = findViewById(R.id.Temperature);
       Description = findViewById(R.id.Description);
       Humidity = findViewById(R.id.Humidity);
       WindSpeed = findViewById(R.id.WindSpeed);
       Search = findViewById(R.id.Search);
       imageView = findViewById(R.id.imageView);
       String URL = "https://api.openweathermap.org/data/2.5/weather?q=";
       String URLs = "&appid=ab583df707a4fe29e379fa2f6bad70cc&units=metric";
       weatherAnimation = findViewById(R.id.weatherAnimation);


        Search.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               CityName.setVisibility(VISIBLE);
               Temperature.setVisibility(VISIBLE);
               Description.setVisibility(VISIBLE);
               Humidity.setVisibility(VISIBLE);
               WindSpeed.setVisibility(VISIBLE);
               Log.d("MainActivity", URL + EditText.getText().toString() + URLs);

               //  Create a RequestQueue (this sends requests)
               RequestQueue queue = Volley.newRequestQueue(MainActivity.this);

               JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                       Request.Method.GET,
                       URL + EditText.getText().toString() + URLs,
                       null,
                       new Response.Listener<JSONObject>() {
                           @Override
                           public void onResponse(JSONObject jsonObject) {
                               try {
                                   // Extract data
                                   String city = jsonObject.getString("name");
                                   JSONObject main = jsonObject.getJSONObject("main");
                                   double temp = main.getDouble("temp");
                                   int humidity = main.getInt("humidity");

                                   JSONArray weatherArray = jsonObject.getJSONArray("weather");
                                   JSONObject weather = weatherArray.getJSONObject(0);
                                   String description = weather.getString("description");
                                   String iconCode = weather.getString("icon");
                                   String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";

                                   Glide.with(MainActivity.this)
                                           .load(iconUrl)
                                           .into(imageView);

                                   JSONObject wind = jsonObject.getJSONObject("wind");
                                   double windSpeed = wind.getDouble("speed");

                                   // Update TextViews
                                   CityName.setText("City: " + city);
                                   Temperature.setText("Temp: " + temp + "°C");
                                   Description.setText("Condition: " + description);
                                   Humidity.setText("Humidity: " + humidity + "%");
                                   WindSpeed.setText("Wind: " + windSpeed + " m/s");

                                   //  Lottie Animation code here
                                   String weatherMain = weather.getString("main");
                                   switch (weatherMain) {
                                       case "Clear":
                                           weatherAnimation.setAnimation(R.raw.sunny);
                                           break;
                                       case "Clouds":
                                           weatherAnimation.setAnimation(R.raw.cloudy);
                                           break;
                                       case "Rain":
                                       case "Drizzle":
                                           weatherAnimation.setAnimation(R.raw.rainy);
                                           break;
                                       case "Snow":
                                           weatherAnimation.setAnimation(R.raw.snowy);
                                           break;
                                       case "Thunderstorm":
                                           weatherAnimation.setAnimation(R.raw.thundry);
                                           break;
                                       default:
                                           weatherAnimation.setAnimation(R.raw.sunny);
                                   }
                                   weatherAnimation.playAnimation();

                               } catch (Exception e) {
                                   e.printStackTrace();
                               }
                           }
                       },
                       new Response.ErrorListener() {
                           @Override
                           public void onErrorResponse(VolleyError error) {
                               Log.d("MainActivity", "Error: " + error.toString());
                           }
                       }
               );

               // Add the request to the queue
               queue.add(jsonObjectRequest);

           }
       });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}