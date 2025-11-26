package com.example.twoyou;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RatingBar;
import android.widget.TextView;

import java.util.List;

public class ProvidersAdapter extends ArrayAdapter<Provider> {
    private final LayoutInflater inflater;

    public ProvidersAdapter(Context ctx, List<Provider> items) {
        super(ctx, 0, items);
        inflater = LayoutInflater.from(ctx);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Holder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.list_item_provider, parent, false);
            h = new Holder();
            h.name = convertView.findViewById(R.id.tvName);
            h.price = convertView.findViewById(R.id.tvPrice);
            h.rating = convertView.findViewById(R.id.ratingBar);
            convertView.setTag(h);
        } else {
            h = (Holder) convertView.getTag();
        }

        Provider p = getItem(position);
        if (p != null) {
            h.name.setText(p.name);
            h.price.setText("$" + p.pricePerHour + "/hr");
            h.rating.setRating((float) p.rating);
        }
        return convertView;
    }

    static class Holder {
        TextView name;
        TextView price;
        RatingBar rating;
    }
}
