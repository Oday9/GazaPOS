package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Customer;

public final class CustomerDetailsFragment extends Fragment {
    private static final String ARG_CUSTOMER_ID = "customer_id";
    private android.widget.TextView summary;

    public static CustomerDetailsFragment newInstance(long customerId) {
        CustomerDetailsFragment fragment = new CustomerDetailsFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARG_CUSTOMER_ID, customerId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        long customerId = requireArguments().getLong(ARG_CUSTOMER_ID);
        LinearLayout root = Ui.column(requireContext());
        summary = Ui.text(requireContext(), "", R.dimen.text_body);
        root.addView(summary);

        LinearLayout actions = new LinearLayout(requireContext());
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.addView(Ui.button(requireContext(), R.string.edit),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        actions.addView(Ui.button(requireContext(), R.string.record_debt_payment),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(actions);
        actions.getChildAt(0).setOnClickListener(view ->
                ((MainActivity) requireActivity()).openCustomerForm(customerId));
        actions.getChildAt(1).setOnClickListener(view ->
                Ui.toast(requireContext(), R.string.phase3_placeholder));

        TabLayout tabs = new TabLayout(requireContext());
        ViewPager2 pager = new ViewPager2(requireContext());
        pager.setAdapter(new HistoryPages(this, customerId));
        new TabLayoutMediator(tabs, pager, (tab, position) ->
                tab.setText(getString(position == 0
                        ? R.string.customer_purchases : R.string.customer_payments))).attach();
        root.addView(tabs);
        root.addView(pager, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        ((MainActivity) requireActivity()).getRepository().getCustomers()
                .observe(getViewLifecycleOwner(), customers -> updateSummary(customers, customerId));
        return root;
    }

    private void updateSummary(List<Customer> customers, long customerId) {
        if (customers != null) {
            for (Customer customer : customers) {
                if (customer.id == customerId) {
                    summary.setText(getString(R.string.customer_details_summary, customer.name,
                            customer.phone, customer.debtBalance,
                            customer.notes == null ? "" : customer.notes));
                    return;
                }
            }
        }
        summary.setText(R.string.customer_missing);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(R.string.screen_customer_details);
    }

    private static final class HistoryPages extends androidx.viewpager2.adapter.FragmentStateAdapter {
        private final long customerId;

        HistoryPages(@NonNull Fragment fragment, long customerId) {
            super(fragment);
            this.customerId = customerId;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return CustomerHistoryFragment.newInstance(customerId, position == 1);
        }

        @Override
        public int getItemCount() {
            return 2;
        }
    }
}
