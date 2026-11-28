package com.example.inputcontrols;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;
import java.util.Locale;

public class RezervacijaActivity extends AppCompatActivity {

    public static final String EXTRA_DEVICE = "com.example.inputcontrols.EXTRA_DEVICE";

    private String deviceName = "";
    private String selectedServiceType = "";
    private String selectedDateFormatted = "";
    private String selectedTimeFormatted = "";
    private String selectedContactMethod = "";

    private int selectedYear = -1;
    private int selectedMonth = -1;
    private int selectedDay = -1;
    private int selectedHour = -1;
    private int selectedMinute = -1;

    private EditText etName;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etIssueDesc;
    private Spinner spinnerServiceType;
    private TextView tvSelectedDate;
    private TextView tvSelectedTime;
    private RadioGroup rgContactMethod;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rezervacija);

        // Retrieve passed device name
        if (getIntent() != null && getIntent().hasExtra(EXTRA_DEVICE)) {
            deviceName = getIntent().getStringExtra(EXTRA_DEVICE);
        }
        if (TextUtils.isEmpty(deviceName)) {
            deviceName = getString(R.string.reservation_title_default);
        }

        // Apply window insets for edge-to-edge support
        View headerLayout = findViewById(R.id.header_layout_rezervacija);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_rezervacija), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            headerLayout.setPadding(
                    headerLayout.getPaddingLeft(),
                    systemBars.top + 16,
                    headerLayout.getPaddingRight(),
                    headerLayout.getPaddingBottom()
            );
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup Header Title & Back Button
        TextView tvHeaderTitle = findViewById(R.id.tv_header_title);
        tvHeaderTitle.setText(getString(R.string.reservation_title_format, deviceName));

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        // Initialize form views
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etIssueDesc = findViewById(R.id.et_issue_desc);
        spinnerServiceType = findViewById(R.id.spinner_service_type);
        tvSelectedDate = findViewById(R.id.tv_selected_date);
        tvSelectedTime = findViewById(R.id.tv_selected_time);
        rgContactMethod = findViewById(R.id.rg_contact_method);
        View cardSelectDate = findViewById(R.id.card_select_date);
        View cardSelectTime = findViewById(R.id.card_select_time);
        Button btnConfirmReservation = findViewById(R.id.btn_confirm_reservation);

        // Setup Spinner
        setupSpinner();

        // Setup Date & Time Picker Triggers
        cardSelectDate.setOnClickListener(v -> showDatePicker());
        cardSelectTime.setOnClickListener(v -> showTimePicker());

        // Setup RadioGroup for Contact Method
        setupRadioGroup();

        // Setup Confirmation Button
        btnConfirmReservation.setOnClickListener(v -> validateAndConfirmReservation());

        // Restore state if available
        if (savedInstanceState != null) {
            restoreInstanceState(savedInstanceState);
        }
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.vrste_posega,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerServiceType.setAdapter(adapter);

        spinnerServiceType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedServiceType = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedServiceType = "";
            }
        });
    }

    private void setupRadioGroup() {
        rgContactMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_email) {
                selectedContactMethod = getString(R.string.radio_email);
            } else if (checkedId == R.id.rb_call) {
                selectedContactMethod = getString(R.string.radio_call);
            } else if (checkedId == R.id.rb_sms) {
                selectedContactMethod = getString(R.string.radio_sms);
            }

            if (!TextUtils.isEmpty(selectedContactMethod)) {
                Toast.makeText(
                        RezervacijaActivity.this,
                        getString(R.string.toast_contact_method, selectedContactMethod),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void showDatePicker() {
        DialogFragment datePickerFragment = new DatePickerFragment();
        datePickerFragment.show(getSupportFragmentManager(), "datePicker");
    }

    private void showTimePicker() {
        DialogFragment timePickerFragment = new TimePickerFragment();
        timePickerFragment.show(getSupportFragmentManager(), "timePicker");
    }

    public void processDatePickerResult(int year, int month, int dayOfMonth) {
        selectedYear = year;
        selectedMonth = month;
        selectedDay = dayOfMonth;

        selectedDateFormatted = String.format(Locale.getDefault(), "%02d. %02d. %d", dayOfMonth, month + 1, year);
        tvSelectedDate.setText(selectedDateFormatted);
    }

    public void processTimePickerResult(int hourOfDay, int minute) {
        selectedHour = hourOfDay;
        selectedMinute = minute;

        selectedTimeFormatted = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
        tvSelectedTime.setText(selectedTimeFormatted);
    }

    private void validateAndConfirmReservation() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
        String issueDesc = etIssueDesc.getText() != null ? etIssueDesc.getText().toString().trim() : "";

        boolean isValid = true;
        View firstErrorView = null;

        // Validate Name
        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.error_name_required));
            isValid = false;
            firstErrorView = etName;
        }

        // Validate Email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError(getString(R.string.error_email_required));
            isValid = false;
            if (firstErrorView == null) firstErrorView = etEmail;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email_invalid));
            isValid = false;
            if (firstErrorView == null) firstErrorView = etEmail;
        }

        // Validate Phone
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError(getString(R.string.error_phone_required));
            isValid = false;
            if (firstErrorView == null) firstErrorView = etPhone;
        }

        // Validate Issue Description
        if (TextUtils.isEmpty(issueDesc)) {
            etIssueDesc.setError(getString(R.string.error_desc_required));
            isValid = false;
            if (firstErrorView == null) firstErrorView = etIssueDesc;
        }

        // Validate Date selection
        if (selectedYear == -1 || selectedMonth == -1 || selectedDay == -1 || TextUtils.isEmpty(selectedDateFormatted)) {
            Toast.makeText(this, R.string.error_date_required, Toast.LENGTH_SHORT).show();
            isValid = false;
            if (firstErrorView == null) firstErrorView = findViewById(R.id.card_select_date);
        } else {
            // Check if date is in the past
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            Calendar chosenDate = Calendar.getInstance();
            chosenDate.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0);
            chosenDate.set(Calendar.MILLISECOND, 0);

            if (chosenDate.before(today)) {
                Toast.makeText(this, R.string.error_date_past, Toast.LENGTH_LONG).show();
                isValid = false;
                if (firstErrorView == null) firstErrorView = findViewById(R.id.card_select_date);
            }
        }

        // Validate Time selection
        if (selectedHour == -1 || selectedMinute == -1 || TextUtils.isEmpty(selectedTimeFormatted)) {
            Toast.makeText(this, R.string.error_time_required, Toast.LENGTH_SHORT).show();
            isValid = false;
            if (firstErrorView == null) firstErrorView = findViewById(R.id.card_select_time);
        }

        // Validate Contact Method selection
        if (TextUtils.isEmpty(selectedContactMethod)) {
            Toast.makeText(this, R.string.error_contact_method_required, Toast.LENGTH_SHORT).show();
            isValid = false;
            if (firstErrorView == null) firstErrorView = rgContactMethod;
        }

        if (!isValid) {
            if (firstErrorView != null) {
                firstErrorView.requestFocus();
            }
            Toast.makeText(this, R.string.error_fix_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        // If all valid, show confirmation AlertDialog
        showConfirmationDialog(name, email, phone, issueDesc);
    }

    private void showConfirmationDialog(String name, String email, String phone, String issueDesc) {
        // Summary: naprava, vrsta posega, ime, datum, ura, kontakt
        StringBuilder summaryBuilder = new StringBuilder();
        summaryBuilder.append(deviceName).append(" • ").append(selectedServiceType).append("\n");
        summaryBuilder.append(name).append("\n");
        summaryBuilder.append(selectedDateFormatted).append(" ob ").append(selectedTimeFormatted).append("\n");
        summaryBuilder.append(getString(R.string.dialog_contact_label, selectedContactMethod)).append("\n\n");
        summaryBuilder.append(getString(R.string.dialog_question));

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_confirm_title)
                .setMessage(summaryBuilder.toString())
                .setPositiveButton(R.string.dialog_btn_confirm, (dialog, which) -> {
                    Toast.makeText(RezervacijaActivity.this, R.string.toast_success_submission, Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(R.string.dialog_btn_cancel, (dialog, which) -> {
                    // Do nothing - user stays in the form as requested
                    dialog.dismiss();
                })
                .setCancelable(false)
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("deviceName", deviceName);
        outState.putString("selectedServiceType", selectedServiceType);
        outState.putString("selectedDateFormatted", selectedDateFormatted);
        outState.putString("selectedTimeFormatted", selectedTimeFormatted);
        outState.putString("selectedContactMethod", selectedContactMethod);
        outState.putInt("selectedYear", selectedYear);
        outState.putInt("selectedMonth", selectedMonth);
        outState.putInt("selectedDay", selectedDay);
        outState.putInt("selectedHour", selectedHour);
        outState.putInt("selectedMinute", selectedMinute);
    }

    private void restoreInstanceState(@NonNull Bundle savedInstanceState) {
        deviceName = savedInstanceState.getString("deviceName", deviceName);
        selectedServiceType = savedInstanceState.getString("selectedServiceType", selectedServiceType);
        selectedDateFormatted = savedInstanceState.getString("selectedDateFormatted", "");
        selectedTimeFormatted = savedInstanceState.getString("selectedTimeFormatted", "");
        selectedContactMethod = savedInstanceState.getString("selectedContactMethod", "");
        selectedYear = savedInstanceState.getInt("selectedYear", -1);
        selectedMonth = savedInstanceState.getInt("selectedMonth", -1);
        selectedDay = savedInstanceState.getInt("selectedDay", -1);
        selectedHour = savedInstanceState.getInt("selectedHour", -1);
        selectedMinute = savedInstanceState.getInt("selectedMinute", -1);

        if (!TextUtils.isEmpty(selectedDateFormatted)) {
            tvSelectedDate.setText(selectedDateFormatted);
        }
        if (!TextUtils.isEmpty(selectedTimeFormatted)) {
            tvSelectedTime.setText(selectedTimeFormatted);
        }
    }

    // DialogFragment for DatePicker
    public static class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

        @NonNull
        @Override
        public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
            RezervacijaActivity activity = (RezervacijaActivity) getActivity();
            int year, month, day;

            if (activity != null && activity.selectedYear != -1) {
                year = activity.selectedYear;
                month = activity.selectedMonth;
                day = activity.selectedDay;
            } else {
                Calendar c = Calendar.getInstance();
                year = c.get(Calendar.YEAR);
                month = c.get(Calendar.MONTH);
                day = c.get(Calendar.DAY_OF_MONTH);
            }

            return new DatePickerDialog(requireContext(), this, year, month, day);
        }

        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            RezervacijaActivity activity = (RezervacijaActivity) getActivity();
            if (activity != null) {
                activity.processDatePickerResult(year, month, dayOfMonth);
            }
        }
    }

    // DialogFragment for TimePicker
    public static class TimePickerFragment extends DialogFragment implements TimePickerDialog.OnTimeSetListener {

        @NonNull
        @Override
        public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
            RezervacijaActivity activity = (RezervacijaActivity) getActivity();
            int hour, minute;

            if (activity != null && activity.selectedHour != -1) {
                hour = activity.selectedHour;
                minute = activity.selectedMinute;
            } else {
                Calendar c = Calendar.getInstance();
                hour = c.get(Calendar.HOUR_OF_DAY);
                minute = c.get(Calendar.MINUTE);
            }

            return new TimePickerDialog(
                    requireContext(),
                    this,
                    hour,
                    minute,
                    DateFormat.is24HourFormat(requireContext())
            );
        }

        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            RezervacijaActivity activity = (RezervacijaActivity) getActivity();
            if (activity != null) {
                activity.processTimePickerResult(hourOfDay, minute);
            }
        }
    }
}
