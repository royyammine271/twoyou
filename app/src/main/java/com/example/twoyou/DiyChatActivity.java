package com.example.twoyou;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.example.twoyou.net.ApiClient;
import com.example.twoyou.net.AiApi;
import com.example.twoyou.net.dto.AssistReq;
import com.example.twoyou.net.dto.AssistResp;
import com.example.twoyou.net.dto.ChatTurn;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DiyChatActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;
    private final ArrayList<String> msgs = new ArrayList<>();
    private final ArrayList<ChatTurn> convo = new ArrayList<>();

    private ListView chatList;
    private EditText etMsg;
    private Button btnSend;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_diy_chat);

        chatList = findViewById(R.id.chatList);
        etMsg = findViewById(R.id.etMsg);
        btnSend = findViewById(R.id.btnSend);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, msgs);
        chatList.setAdapter(adapter);

        // Seed a greeting from the assistant
        addLocal("Assistant", "Hi! Tell me the problem (e.g., ‘sink U-bend is leaking’). I’ll guide you safely.");

        btnSend.setOnClickListener(v -> {
            String text = etMsg.getText().toString().trim();
            if (text.isEmpty()) return;
            etMsg.setText("");
            addLocal("You", text);
            convo.add(new ChatTurn("user", text));   // role: "user" | "assistant" | "system"
            askAssistant();
        });
    }

    private void askAssistant() {
        btnSend.setEnabled(false);

        // Keep only the last ~8 turns
        List<ChatTurn> recent = convo.size() > 8 ? convo.subList(convo.size() - 8, convo.size()) : convo;
        AssistReq body = new AssistReq(new ArrayList<>(recent), "home repair");

        AiApi ai = ApiClient.getAi(this);
        ai.assist(body).enqueue(new Callback<AssistResp>() {
            @Override public void onResponse(Call<AssistResp> call, Response<AssistResp> resp) {
                btnSend.setEnabled(true);
                if (!resp.isSuccessful() || resp.body() == null) {
                    Toast.makeText(DiyChatActivity.this, "AI error: " + resp.code(), Toast.LENGTH_SHORT).show();
                    return;
                }
                String reply = resp.body().getReply() == null ? "(no reply)" : resp.body().getReply();
                addLocal("Assistant", reply);
                convo.add(new ChatTurn("assistant", reply));
            }
            @Override public void onFailure(Call<AssistResp> call, Throwable t) {
                btnSend.setEnabled(true);
                Toast.makeText(DiyChatActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addLocal(String who, String text) {
        msgs.add(who + ": " + text);
        adapter.notifyDataSetChanged();
        chatList.post(() -> chatList.setSelection(adapter.getCount() - 1)); // auto-scroll
    }
}
