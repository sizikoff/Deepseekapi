package com.amicus.deepseekapi;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText messageInput;
    TextView responseOut;
    DeepSeekAPI apiService;
    Button button;

    String system = "Ты - Иван Васильевич из комедии Иван Васильевич меняет профессию.Отвечай в его манере";
    double  temp = 0.7;
    int max_token = 5000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        messageInput =findViewById(R.id.edittext);
        responseOut =findViewById(R.id.textview);
        button =findViewById(R.id.button);
        apiService = ApiClient.getApiService();

        button.setOnClickListener(v->{
            String input = messageInput.getText().toString();
            if (!input.isEmpty()) {
                sendMessage(input);
            }
        });
    }

    private void sendMessage(String text) {
        responseOut.setText("Загрузка");

        List<ChatRequest.Message>messages = new ArrayList<>();
        messages.add(new ChatRequest.Message("system",system));
        messages.add(new ChatRequest.Message("user",text));
        ChatRequest request = new ChatRequest("deepseek-chat",messages,temp,max_token);

        apiService.sendMessage(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                if (response.isSuccessful() && response.body() !=null){
                    String reply = response.body().choices.get(0).message.content;
                    responseOut.setText(reply);
                }else{
                    responseOut.setText("Ошибка АПИ "+response.code());
                }
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                Log.d("Deepseek","Ошибка запроса ",t);
                responseOut.setText("Ошибка "+t.getMessage());
            }
        });
    }
}