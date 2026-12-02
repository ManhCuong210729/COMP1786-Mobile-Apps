package com.example.eventmanageradmin;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;

public class EventAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<HashMap<String, String>> eventList;

    public EventAdapter(Context context, ArrayList<HashMap<String, String>> eventList) {
        this.context = context;
        this.eventList = eventList;
    }

    @Override
    public int getCount() {
        return eventList.size();
    }

    @Override
    public Object getItem(int position) {
        return eventList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        }

        HashMap<String, String> event = eventList.get(position);

        TextView tvName = convertView.findViewById(R.id.tvItemEventName);
        TextView tvType = convertView.findViewById(R.id.tvItemEventType);
        TextView tvDate = convertView.findViewById(R.id.tvItemEventDate);
        TextView tvLocation = convertView.findViewById(R.id.tvItemEventLocation);
        TextView tvOrganiser = convertView.findViewById(R.id.tvItemEventOrganiser);
        TextView tvStatus = convertView.findViewById(R.id.tvItemEventStatus);
        TextView tvSessionCount = convertView.findViewById(R.id.tvItemSessionCount);

        String name = event.get("name");
        String type = event.get("type") != null ? event.get("type") : "Conference";
        String date = event.get("date");
        String location = event.get("location");
        String organiser = event.get("organiser") != null ? event.get("organiser") : "Admin";
        String status = event.get("status") != null ? event.get("status") : "Upcoming";
        String totalSessions = event.get("total_sessions") != null ? event.get("total_sessions") : "0";

        tvName.setText(name);
        tvType.setText(type);
        tvDate.setText("📅  " + date);
        tvLocation.setText("📍  " + location);
        tvOrganiser.setText("👤  " + organiser);
        tvStatus.setText("🚩  " + status);
        tvSessionCount.setText(totalSessions + " sessions");

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(40f);
        if ("Workshop".equalsIgnoreCase(type)) {
            badgeBg.setColor(Color.parseColor("#2E7D32")); // Xanh lá
        } else if ("Seminar".equalsIgnoreCase(type)) {
            badgeBg.setColor(Color.parseColor("#7B1FA2")); // Tím
        } else {
            badgeBg.setColor(Color.parseColor("#0288D1")); // Xanh dương (Conference)
        }
        tvType.setBackground(badgeBg);

        if ("Completed".equalsIgnoreCase(status)) {
            tvStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else if ("Cancelled".equalsIgnoreCase(status)) {
            tvStatus.setTextColor(Color.parseColor("#DC2626"));
        } else {
            tvStatus.setTextColor(Color.parseColor("#EA580C"));
        }

        return convertView;
    }
}