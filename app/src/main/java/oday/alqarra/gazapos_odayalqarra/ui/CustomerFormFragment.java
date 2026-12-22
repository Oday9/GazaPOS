package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.regex.Pattern;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.PosRepository;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Customer;

public final class CustomerFormFragment extends Fragment {
    private static final String ARG_CUSTOMER_ID = "customer_id";
    private static final Pattern PALESTINIAN_PHONE = Pattern.compile(
            "^(05[0-9]{8}|\\+?9705[0-9]{8}|\\+?9725[0-9]{8})$");

    public static CustomerFormFragment newInstance(long customerId) {
        CustomerFormFragment fragment = new CustomerFormFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARG_CUSTOMER_ID, customerId);
        fragment.setArguments(arguments);
        return fragment;
    }

    private PosRepository repository;
    private EditText nameField;
    private EditText phoneField;
    private EditText notesField;
    private Customer existingCustomer;

    @Nullable
    @Override
    public android.view.View onCreateView(@NonNull android.view.LayoutInflater inflater,
                                         @Nullable ViewGroup container,
                                         @Nullable Bundle savedInstanceState) {
        repository = ((MainActivity) requireActivity()).getRepository();
        long customerId = requireArguments().getLong(ARG_CUSTOMER_ID, -1);
        ScrollView scroll = new ScrollView(requireContext());
        LinearLayout form = Ui.column(requireContext());
        nameField = Ui.textEdit(requireContext(), R.string.customer_name);
        phoneField = Ui.edit(requireContext(), R.string.customer_phone,
                android.text.InputType.TYPE_CLASS_PHONE);
        notesField = Ui.textEdit(requireContext(), R.string.customer_notes);
        notesField.setSingleLine(false);
        notesField.setMinLines(3);
        form.addView(nameField);
        form.addView(phoneField);
        form.addView(notesField);
        form.addView(Ui.button(requireContext(), R.string.save));
        form.getChildAt(form.getChildCount() - 1).setOnClickListener(view ->
                saveCustomer(customerId));
        scroll.addView(form);

        if (customerId >= 0) {
            repository.getCustomers().observe(getViewLifecycleOwner(), customers -> {
                if (existingCustomer == null && customers != null) {
                    for (Customer customer : customers) {
                        if (customer.id == customerId) {
                            existingCustomer = customer;
                            nameField.setText(customer.name);
                            phoneField.setText(customer.phone);
                            notesField.setText(customer.notes);
                            break;
                        }
                    }
                }
            });
        }
        return scroll;
    }

    private void saveCustomer(long customerId) {
        String name = nameField.getText().toString().trim();
        String phone = phoneField.getText().toString().trim().replaceAll("[\\s()-]", "");
        String notes = notesField.getText().toString().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            Ui.toast(requireContext(), R.string.error_required);
            return;
        }
        if (!PALESTINIAN_PHONE.matcher(phone).matches()) {
            Ui.toast(requireContext(), R.string.error_phone);
            return;
        }
        if (customerId >= 0 && existingCustomer == null) {
            Ui.toast(requireContext(), R.string.error_customer_not_ready);
            return;
        }
        double debtBalance = existingCustomer == null ? 0 : existingCustomer.debtBalance;
        Long reminderDate = existingCustomer == null ? null : existingCustomer.reminderDate;
        Customer customer = new Customer(customerId < 0 ? 0 : customerId, name, phone, notes,
                debtBalance, reminderDate);
        PosRepository.WriteCallback callback = new PosRepository.WriteCallback() {
            @Override
            public void onSuccess(long rowId) {
                if (isAdded()) {
                    Ui.toast(requireContext(), R.string.saved);
                    ((MainActivity) requireActivity()).navigateToCustomers();
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    Ui.toast(requireContext(), R.string.error_database);
                }
            }
        };
        if (customerId < 0) {
            repository.insertCustomer(customer, callback);
        } else {
            repository.updateCustomer(customer, callback);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(
                requireArguments().getLong(ARG_CUSTOMER_ID, -1) < 0
                        ? R.string.screen_add_customer : R.string.screen_edit_customer);
    }
}
