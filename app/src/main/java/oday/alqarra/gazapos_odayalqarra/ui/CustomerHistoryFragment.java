package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Invoice;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Payment;

public final class CustomerHistoryFragment extends Fragment {
    private static final String ARG_CUSTOMER_ID = "customer_id";
    private static final String ARG_PAYMENTS = "payments";
    private PosTextAdapter adapter;
    private android.widget.TextView emptyView;

    public static CustomerHistoryFragment newInstance(long customerId, boolean showPayments) {
        CustomerHistoryFragment fragment = new CustomerHistoryFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARG_CUSTOMER_ID, customerId);
        arguments.putBoolean(ARG_PAYMENTS, showPayments);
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
            }

            @Override
            public boolean onRowLongClick(PosTextAdapter.Row row) {
                return false;
            }
        });
        recyclerView.setAdapter(adapter);
        root.addView(recyclerView, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        emptyView = Ui.text(requireContext(), getString(R.string.empty_history), R.dimen.text_body);
        emptyView.setGravity(android.view.Gravity.CENTER);
        root.addView(emptyView, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        long customerId = requireArguments().getLong(ARG_CUSTOMER_ID);
        boolean showPayments = requireArguments().getBoolean(ARG_PAYMENTS);
        if (showPayments) {
            ((MainActivity) requireActivity()).getRepository().getPayments()
                    .observe(getViewLifecycleOwner(), rows -> renderPayments(rows, customerId));
        } else {
            ((MainActivity) requireActivity()).getRepository().getInvoices()
                    .observe(getViewLifecycleOwner(), rows -> renderInvoices(rows, customerId));
        }
        return root;
    }

    private void renderInvoices(List<Invoice> invoices, long customerId) {
        List<PosTextAdapter.Row> rows = new ArrayList<>();
        if (invoices != null) {
            for (Invoice invoice : invoices) {
                if (invoice.customerId != null && invoice.customerId == customerId) {
                    String date = DateFormat.getDateInstance(DateFormat.SHORT)
                            .format(new Date(invoice.dateTime));
                    rows.add(new PosTextAdapter.Row(invoice.id, invoice.number,
                            getString(R.string.customer_invoice_row, invoice.total, date), ""));
                }
            }
        }
        showRows(rows);
    }

    private void renderPayments(List<Payment> payments, long customerId) {
        List<PosTextAdapter.Row> rows = new ArrayList<>();
        if (payments != null) {
            for (Payment payment : payments) {
                if (payment.customerId != null && payment.customerId == customerId) {
                    String date = DateFormat.getDateInstance(DateFormat.SHORT)
                            .format(new Date(payment.dateTime));
                    rows.add(new PosTextAdapter.Row(payment.id,
                            getString(R.string.customer_payment_title, payment.amount),
                            getString(R.string.customer_payment_row, payment.method, date), ""));
                }
            }
        }
        showRows(rows);
    }

    private void showRows(List<PosTextAdapter.Row> rows) {
        adapter.submitRows(rows);
        Ui.setVisible(emptyView, rows.isEmpty());
    }
}
