package com.example.twoyou;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class ChatAdapter extends ArrayAdapter<String> {
    private final LayoutInflater inflater;
    public ChatAdapter(Context ctx, List<String> items) {
        super(ctx, 0, items);
        inflater = LayoutInflater.from(ctx);
    }
    @Override
    public View getView(int pos, View convertView, ViewGroup parent) {
        if (convertView == null)
            convertView = inflater.inflate(R.layout.item_chat_message, parent, false);
        TextView tv = convertView.findViewById(R.id.tvChat);
        tv.setText(getItem(pos));
        return convertView;
    }
}
