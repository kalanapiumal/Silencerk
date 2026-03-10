package com.appsilencer.app.ui;

import android.app.Dialog;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.appsilencer.app.R;

import java.util.ArrayList;
import java.util.List;

public class AddNumberDialog {

    public interface OnNumberAddedListener {
        void onNumberAdded(String number);
    }

    private final Context context;
    private final OnNumberAddedListener listener;

    public AddNumberDialog(Context context, OnNumberAddedListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void show() {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_number, null);
        EditText etNumber = view.findViewById(R.id.et_phone_number);
        AutoCompleteTextView actvContact = view.findViewById(R.id.actv_contact);

        // Load contacts for autocomplete
        loadContacts(actvContact, etNumber);

        new AlertDialog.Builder(context)
                .setTitle(R.string.add_number_title)
                .setView(view)
                .setPositiveButton(R.string.add, (d, w) -> {
                    String number = etNumber.getText().toString().trim();
                    if (!number.isEmpty()) {
                        listener.onNumberAdded(number);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void loadContacts(AutoCompleteTextView actv, EditText etNumber) {
        List<String> contactNames = new ArrayList<>();

        try {
            Uri uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
            Cursor cursor = context.getContentResolver().query(
                    uri,
                    new String[]{
                            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                            ContactsContract.CommonDataKinds.Phone.NUMBER
                    },
                    null, null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            );

            List<String[]> contacts = new ArrayList<>();
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String name = cursor.getString(0);
                    String number = cursor.getString(1);
                    contacts.add(new String[]{name + " (" + number + ")", number});
                    contactNames.add(name + " (" + number + ")");
                }
                cursor.close();
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                    android.R.layout.simple_dropdown_item_1line, contactNames);
            actv.setAdapter(adapter);
            actv.setThreshold(1);

            actv.setOnItemClickListener((parent, view, position, id) -> {
                String selected = contactNames.get(position);
                for (String[] contact : contacts) {
                    if (contact[0].equals(selected)) {
                        etNumber.setText(contact[1]);
                        break;
                    }
                }
            });

        } catch (SecurityException e) {
            // Contacts permission not granted, just allow manual entry
        }
    }
}
