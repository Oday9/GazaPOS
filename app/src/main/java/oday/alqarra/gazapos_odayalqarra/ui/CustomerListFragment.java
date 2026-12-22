package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Customer;

public final class CustomerListFragment extends Fragment {
    private static final String ARG_DEBTORS_ONLY = "debtors_only";
    private PosTextAdapter adapter;
    private android.widget.TextView emptyView;

    public static CustomerListFragment newInstance(boolean debtorsOnly) {
        CustomerListFragment fragment = new CustomerListFragment();
        Bundle arguments = new Bundle();
        arguments.putBoolean(ARG_DEBTORS_ONLY, debtorsOnly);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.widget.FrameLayout root = new android.widget.FrameLayout(requireContext());
        RecyclerView recyclerView = Ui.recyclerView(requireContext());
        adapter = new PosTextAdapter(requireContext(), new PosTextAdapter.OnRowClickListener() {
            @Override
            public void onRowClick(PosTextAdapter.Row row) {
                ((MainActivity) requireActivity()).openCustomerDetails(row.id);
            }

            @Override
            public boolean onRowLongClick(PosTextAdapter.Row row) {
                ((MainActivity) requireActivity()).openCustomerForm(row.id);
                return true;
            }
        });
        recyclerView.setAdapter(adapter);
        root.addView(recyclerView, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        emptyView = Ui.text(requireContext(), getString(R.string.empty_customers),
                R.dimen.text_body);
        emptyView.setGravity(android.view.Gravity.CENTER);
        root.addView(emptyView, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ((MainActivity) requireActivity()).getRepository().getCustomers()
                .observe(getViewLifecycleOwner(), this::renderCustomers);
        return root;
    }

    private void renderCustomers(List<Customer> customers) {
        List<Customer> filtered = new ArrayList<>();
        if (customers != null) {
            for (Customer customer : customers) {
                if (!requireArguments().getBoolean(ARG_DEBTORS_ONLY)
                        || customer.debtBalance > 0) {
                    filtered.add(customer);
                }
            }
        }
        if (requireArguments().getBoolean(ARG_DEBTORS_ONLY)) {
            filtered.sort(Comparator.comparingDouble((Customer customer) -> customer.debtBalance)
                    .reversed());
        } else {
            filtered.sort(Comparator.comparing((Customer customer) -> customer.name));
        }
        List<PosTextAdapter.Row> rows = new ArrayList<>();
        for (Customer customer : filtered) {
            rows.add(new PosTextAdapter.Row(customer.id, customer.name,
                    getString(R.string.customer_row, customer.phone, customer.debtBalance), ""));
        }
        adapter.submitRows(rows);
        Ui.setVisible(emptyView, rows.isEmpty());
    }
}
