package com.example.androidcoursework;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.androidcoursework.model.Company;
import com.example.androidcoursework.model.Service;

import java.util.List;
import java.util.Locale;

public class ServiceAdapter extends ArrayAdapter<Service> {

    public ServiceAdapter(Context context, List<Service> services) {
        super(context, R.layout.service_unit_component, services);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.service_unit_component, parent, false);
        }

        Service service = getItem(position);
        TextView title = convertView.findViewById(R.id.serviceTitle);
        TextView price = convertView.findViewById(R.id.servicePrice);
        TextView company = convertView.findViewById(R.id.serviceCompany);
        TextView details = convertView.findViewById(R.id.serviceDetails);
        TextView stats = convertView.findViewById(R.id.serviceStats);

        title.setText(service.getTitle());
        price.setText(format(R.string.service_price_format, service.getPrice()));
        company.setText(getCompanyText(service.getCompany()));

        String duration = getLabel(R.array.service_duration_values,
                R.array.service_duration_labels, service.getServiceDuration());
        String location = getLabel(R.array.service_location_values,
                R.array.service_location_labels, service.getLocation());
        details.setText(join(" · ", duration, location));

        String rating = service.getRating() == null
                ? getContext().getString(R.string.no_rating)
                : format(R.string.service_rating_format, service.getRating());
        stats.setText(join(" · ", rating,
                format(R.string.reservation_count_format, service.getReservationCount())));

        return convertView;
    }

    private String getCompanyText(Company company) {
        if (company == null) return "";
        String name = isEmpty(company.getName()) ? company.getUsername() : company.getName();
        if (isEmpty(name)) {
            name = getContext().getString(R.string.company_unnamed);
        }
        String city = company.getAddress() == null ? null : company.getAddress().getCity();
        return join(", ", name, city);
    }

    private String getLabel(int valuesArray, int labelsArray, String value) {
        if (isEmpty(value)) return "";
        String[] values = getContext().getResources().getStringArray(valuesArray);
        String[] labels = getContext().getResources().getStringArray(labelsArray);
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) return labels[i];
        }
        return value;
    }

    private String format(int stringId, Object value) {
        return String.format(Locale.US, getContext().getString(stringId), value);
    }

    private String join(String separator, String first, String second) {
        if (isEmpty(first)) return second == null ? "" : second;
        if (isEmpty(second)) return first;
        return first + separator + second;
    }

    private boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
}
